package com.example.practica15notificaciones.notifications

import android.R
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.practica15notificaciones.MainActivity

object NotificationHelper {

    const val CHANNEL_ID = "notifyx_general"
    const val CHANNEL_HIGH = "notifyx_important"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val manager = context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

            val general = NotificationChannel(
                CHANNEL_ID,
                "Notificaciones generales",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notificaciones normales de NotifyX"
            }

            val important = NotificationChannel(
                CHANNEL_HIGH,
                "Notificaciones importantes",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones prioritarias"
            }

            manager.createNotificationChannel(general)
            manager.createNotificationChannel(important)
        }
    }

    fun showNotification(
        context: Context,
        title: String,
        message: String,
        channelId: String = CHANNEL_ID,
        source: String = "local"
    ) {

        createChannels(context)

        val intent = Intent(
            context,
            MainActivity::class.java
        ).apply {

            action = Intent.ACTION_VIEW

            data = Uri.parse(
                "notifyx://detail" +
                        "?source=$source" +
                        "&title=${Uri.encode(title)}" +
                        "&message=${Uri.encode(message)}"
            )

            putExtra("source", source)
            putExtra("title", title)
            putExtra("message", message)
            putExtra("route", "detail")

            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(
            context,
            channelId
        )
            .setSmallIcon(R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(message)
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(
                System.currentTimeMillis().toInt(),
                notification
            )
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
}
