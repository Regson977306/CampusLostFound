package com.example.campuslostfound.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.campuslostfound.MainActivity
import com.example.campuslostfound.R

object NotificationHelper {

    private const val CHANNEL_CONFIRMATION_ID = "campus_report_confirmations"
    private const val CHANNEL_MATCH_ID = "campus_matching_items"
    private const val CHANNEL_SYNC_ID = "campus_sync_channel"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val confirmChannel = NotificationChannel(
                CHANNEL_CONFIRMATION_ID,
                "Report Confirmations",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications confirming your submitted lost & found reports."
            }

            val matchChannel = NotificationChannel(
                CHANNEL_MATCH_ID,
                "Matched Items Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when a lost item matches a recently found item."
            }

            val syncChannel = NotificationChannel(
                CHANNEL_SYNC_ID,
                "Campus Sync Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Background updates for campus lost & found items."
            }

            notificationManager.createNotificationChannel(confirmChannel)
            notificationManager.createNotificationChannel(matchChannel)
            notificationManager.createNotificationChannel(syncChannel)
        }
    }

    fun sendReportConfirmationNotification(context: Context, itemName: String, reportType: String) {
        createNotificationChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_CONFIRMATION_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Report Submitted Successfully!")
            .setContentText("Your $reportType report for '$itemName' has been published.")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Your $reportType item report for '$itemName' has been successfully published on the Campus Lost & Found network.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }

    fun sendMatchNotification(context: Context, lostItemName: String, foundLocation: String) {
        createNotificationChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            1,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_MATCH_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Possible Item Match Found!")
            .setContentText("An item matching '$lostItemName' was reported near $foundLocation.")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Campus Alert: A found item matching '$lostItemName' was reported at $foundLocation. Check the feed to verify and claim it!")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify((System.currentTimeMillis() + 1).toInt(), notification)
    }
}
