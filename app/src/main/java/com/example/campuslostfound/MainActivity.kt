
package com.example.campuslostfound

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.campuslostfound.navigation.AppNavigation
import com.example.campuslostfound.notification.NotificationHelper
import com.example.campuslostfound.ui.theme.CampusLostFoundTheme
import com.example.campuslostfound.worker.WorkManagerScheduler

class MainActivity : ComponentActivity() {

    private val requestNotificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize system notification channels
        NotificationHelper.createNotificationChannels(applicationContext)

        // Request notification permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        // Schedule periodic background sync using Jetpack WorkManager
        WorkManagerScheduler.schedulePeriodicSync(applicationContext)

        enableEdgeToEdge()

        setContent {
            CampusLostFoundTheme {
                AppNavigation()
            }
        }
    }
}
