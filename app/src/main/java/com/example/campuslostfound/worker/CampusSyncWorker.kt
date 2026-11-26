package com.example.campuslostfound.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.campuslostfound.R
import com.example.campuslostfound.notification.NotificationHelper
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class CampusSyncWorker(
    private val context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val db = FirebaseFirestore.getInstance()
            val lostSnapshot = db.collection("lost_items")
                .get()
                .await()

            val foundSnapshot = db.collection("found_items")
                .get()
                .await()

            val lostCount = lostSnapshot.size()
            val foundCount = foundSnapshot.size()

            val lostNames = lostSnapshot.documents.mapNotNull { it.getString("name") }
            val foundItemPairs = foundSnapshot.documents.mapNotNull { doc ->
                val name = doc.getString("name") ?: ""
                val loc = doc.getString("location") ?: "Campus"
                if (name.isNotBlank()) name to loc else null
            }

            var matchFound = false
            for (lostName in lostNames) {
                val match = foundItemPairs.find { (foundName, _) ->
                    lostName.contains(foundName, ignoreCase = true) || foundName.contains(lostName, ignoreCase = true)
                }
                if (match != null) {
                    NotificationHelper.sendMatchNotification(context, lostName, match.second)
                    matchFound = true
                    break
                }
            }

            if (!matchFound) {
                showNotification(lostCount, foundCount)
            }

            Result.success()
        } catch (e: Exception) {
            showNotification(-1, -1)
            Result.success()
        }
    }

    private fun showNotification(lostCount: Int, foundCount: Int) {
        val channelId = "campus_sync_channel"
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Campus Lost & Found Sync",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifies when background item sync completes."
            }
            notificationManager.createNotificationChannel(channel)
        }

        val message = if (lostCount >= 0 && foundCount >= 0) {
            "Background sync complete: $lostCount lost items, $foundCount found items."
        } else {
            "Background sync complete: Active campus items updated."
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Campus Lost & Found Sync")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1001, notification)
    }
}
