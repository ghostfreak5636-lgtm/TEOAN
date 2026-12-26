package com.teoan.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.teoan.app.MainActivity
import com.teoan.app.R

/**
 * TEOAN Possession Service
 *
 * This is the heart of the ghost system.
 * In the full version this service:
 * - Runs as a foreground service
 * - Schedules and fires overlay flashes (SYSTEM_ALERT_WINDOW)
 * - Sends high-priority notifications
 * - Escalates based on intensity stored in DataStore
 *
 * Current state: skeleton ready for expansion.
 */
class PossessionService : Service() {

    companion object {
        const val CHANNEL_ID = "teoan_possession"
        const val NOTIFICATION_ID = 666
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = buildNotification("Possession active. Intensity rising.")
        startForeground(NOTIFICATION_ID, notification)

        // TODO: Start the real ghost loop here
        // - Read intensity from DataStore
        // - Schedule next flash
        // - Use WindowManager for overlays when permission is granted

        return START_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "TEOAN Possession",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Ghost flashes and possession alerts"
                setShowBadge(true)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(content: String): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("TEOAN")
            .setContentText(content)
            .setSmallIcon(android.R.drawable.ic_dialog_alert) // replace with real icon later
            .setContentIntent(pending)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .build()
    }
}
