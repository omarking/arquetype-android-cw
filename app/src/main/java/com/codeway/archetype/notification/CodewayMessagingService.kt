package com.codeway.archetype.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.codeway.archetype.MainActivity
import com.codeway.archetype.R
import com.codeway.core.logging.AppLogger
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import javax.inject.Inject

/**
 * Firebase Cloud Messaging service.
 * Handles incoming push notifications and token refresh.
 *
 * Notifications are logged to AppLogger for DevTools visibility.
 * Deep linking is supported via data payload "route" key.
 */
@AndroidEntryPoint
class CodewayMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var appLogger: AppLogger

    companion object {
        private const val TAG = "FCM"
        private const val CHANNEL_ID = "codeway_notifications"
        private const val CHANNEL_NAME = "General"
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Timber.d("FCM Token refreshed: ${token.take(20)}...")
        appLogger.notification(TAG, "Token refreshed", token.take(30) + "...")
        // TODO: Send token to your backend server
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val title = message.notification?.title ?: message.data["title"] ?: "Notification"
        val body = message.notification?.body ?: message.data["body"] ?: ""
        val route = message.data["route"] // For deep linking

        appLogger.notification(
            TAG,
            "Received: $title",
            "Body: $body\nRoute: $route\nData: ${message.data}"
        )

        showNotification(title, body, route)
    }

    private fun showNotification(title: String, body: String, route: String?) {
        createNotificationChannel()

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            route?.let { putExtra("deep_link_route", it) }
        }

        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "General app notifications"
            }
            val notificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}
