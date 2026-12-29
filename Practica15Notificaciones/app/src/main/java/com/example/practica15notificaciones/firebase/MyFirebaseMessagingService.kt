package com.example.practica15notificaciones.firebase

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.example.practica15notificaciones.notifications.NotificationHelper

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)

        Log.d("FCM_TOKEN", token)

        // El token se puede enviar a un servidor
        // para registrar el dispositivo.
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        Log.d("FCM", "Mensaje recibido: ${message.messageId}")

        val data = message.data

        val title = data["title"]
            ?: message.notification?.title
            ?: "NotifyX"

        val body = data["message"]
            ?: message.notification?.body
            ?: "Has recibido una nueva notificación"

        val route = data["route"] ?: "detail"

        Log.d("FCM", "Data Payload: $data")
        Log.d("FCM", "Destino: $route")

        NotificationHelper.showNotification(
            context = this,
            title = title,
            message = body,
            source = "push"
        )
    }
}
