package com.example.practica15notificaciones

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.practica15notificaciones.notifications.NotificationHelper
import com.google.firebase.messaging.FirebaseMessaging

data class NotificationData(
    val title: String,
    val message: String,
    val source: String
)

class MainActivity : ComponentActivity() {

    private val openedNotification =
        mutableStateOf<NotificationData?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        NotificationHelper.createChannels(this)

        openedNotification.value = getNotificationData(intent)

        setContent {
            NotifyXApp(
                notification = openedNotification.value,
                onBack = {
                    openedNotification.value = null
                }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)

        setIntent(intent)

        openedNotification.value = getNotificationData(intent)
    }

    private fun getNotificationData(
        intent: Intent?
    ): NotificationData? {

        if (intent == null) return null

        val uri: Uri? = intent.data

        val route = intent.getStringExtra("route")
            ?: uri?.getQueryParameter("route")

        if (route != "detail" &&
            uri?.scheme != "notifyx"
        ) {
            return null
        }

        val title = intent.getStringExtra("title")
            ?: uri?.getQueryParameter("title")
            ?: "Notificación recibida"

        val message = intent.getStringExtra("message")
            ?: uri?.getQueryParameter("message")
            ?: "Has abierto una notificación."

        val source = intent.getStringExtra("source")
            ?: uri?.getQueryParameter("source")
            ?: "push"

        return NotificationData(
            title = title,
            message = message,
            source = source
        )
    }
}

// DARK MODE COLORS

private val BackgroundDark = Color(0xFF090B12)
private val SurfaceDark = Color(0xFF151925)
private val SurfaceLight = Color(0xFF202637)
private val PurplePrimary = Color(0xFF9B87FF)
private val TextPrimary = Color(0xFFF5F5FA)
private val TextSecondary = Color(0xFF9CA3B5)
private val GreenAccent = Color(0xFF50D6A2)

@Composable
fun NotifyXApp(
    notification: NotificationData?,
    onBack: () -> Unit
) {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = PurplePrimary,
            secondary = GreenAccent,
            background = BackgroundDark,
            surface = SurfaceDark,
            onPrimary = Color.White,
            onBackground = TextPrimary,
            onSurface = TextPrimary
        )
    ) {

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = BackgroundDark
        ) {

            if (notification != null) {
                NotificationDetailScreen(
                    notification = notification,
                    onBack = onBack
                )
            } else {
                HomeScreen()
            }
        }
    }
}

@Composable
fun HomeScreen() {

    val context = androidx.compose.ui.platform.LocalContext.current

    var token by remember { mutableStateOf("Presiona Obtener Token") }
    var tokenLoading by remember { mutableStateOf(false) }
    var permissionGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < 33 ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            permissionGranted = granted
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // HEADER

        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {

            Text(
                text = "Notify",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Text(
                text = "LOCAL & CLOUD NOTIFICATIONS",
                fontSize = 11.sp,
                letterSpacing = 2.sp,
                color = PurplePrimary
            )
        }

        // STATUS

        Card(
            colors = CardDefaults.cardColors(
                containerColor = SurfaceDark
            ),
            shape = RoundedCornerShape(20.dp)
        ) {

            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    "Estado del dispositivo",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .background(
                                if (permissionGranted)
                                    GreenAccent else Color(0xFFFF7272),
                                RoundedCornerShape(50)
                            )
                    )

                    Spacer(Modifier.width(9.dp))

                    Text(
                        if (permissionGranted)
                            "Permisos de notificación habilitados"
                        else
                            "Permisos de notificación pendientes",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }

                Button(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= 33) {
                            permissionLauncher.launch(
                                Manifest.permission.POST_NOTIFICATIONS
                            )
                        } else {
                            permissionGranted = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PurplePrimary
                    )
                ) {
                    Text("Solicitar permisos")
                }
            }
        }

        // LOCAL NOTIFICATIONS

        SectionTitle("01", "Notificaciones locales")

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            ActionCard(
                title = "Notificación normal",
                description = "Canal de importancia DEFAULT",
                buttonText = "Enviar notificación"
            ) {

                NotificationHelper.showNotification(
                    context,
                    "Notificación local",
                    "Esta es una notificación de prueba de NotifyX.",
                    NotificationHelper.CHANNEL_ID
                )
            }

            ActionCard(
                title = "Notificación importante",
                description = "Canal de importancia HIGH",
                buttonText = "Enviar importante"
            ) {

                NotificationHelper.showNotification(
                    context,
                    "¡Notificación importante!",
                    "Esta notificación utiliza un canal de alta importancia.",
                    NotificationHelper.CHANNEL_HIGH
                )
            }
        }

        // FIREBASE

        SectionTitle("02", "Firebase Cloud Messaging")

        Card(
            colors = CardDefaults.cardColors(
                containerColor = SurfaceDark
            ),
            shape = RoundedCornerShape(20.dp)
        ) {

            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    "FCM Registration Token",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Identificador único de registro de este dispositivo.",
                    fontSize = 12.sp,
                    color = TextSecondary
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            SurfaceLight,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(12.dp)
                ) {

                    Text(
                        text = token,
                        fontSize = 11.sp,
                        color = GreenAccent,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = {

                        tokenLoading = true

                        FirebaseMessaging.getInstance()
                            .token
                            .addOnCompleteListener { task ->

                                tokenLoading = false

                                if (task.isSuccessful) {
                                    token = task.result

                                    Log.d(
                                        "FCM_TOKEN",
                                        task.result
                                    )
                                } else {
                                    token = "Error: ${task.exception?.message}"
                                }
                            }
                    },
                    enabled = !tokenLoading,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PurplePrimary
                    )
                ) {

                    Text(
                        if (tokenLoading)
                            "Obteniendo token..."
                        else
                            "Obtener FCM Token"
                    )
                }
            }
        }

        // FOOTER

        Text(
            text = "NOTIFYX • ANDROID PRACTICE 15",
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            color = TextSecondary,
            fontSize = 10.sp,
            letterSpacing = 2.sp
        )
    }
}

@Composable
fun SectionTitle(
    number: String,
    title: String
) {

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            number,
            color = PurplePrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )

        Spacer(Modifier.width(12.dp))

        Text(
            title,
            color = TextPrimary,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ActionCard(
    title: String,
    description: String,
    buttonText: String,
    onClick: () -> Unit
) {

    Card(
        colors = CardDefaults.cardColors(
            containerColor = SurfaceDark
        ),
        shape = RoundedCornerShape(18.dp)
    ) {

        Column(
            modifier = Modifier.padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Text(
                title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                description,
                fontSize = 12.sp,
                color = TextSecondary
            )

            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SurfaceLight
                )
            ) {

                Text(
                    buttonText,
                    color = PurplePrimary
                )
            }
        }
    }
}

@Composable
fun NotificationDetailScreen(
    notification: NotificationData,
    onBack: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {

        Text(
            text = "NOTIFYX / DETAIL",
            color = PurplePrimary,
            fontSize = 12.sp,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(25.dp))

        Text(
            text = "Notificación recibida",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = SurfaceDark
            ),
            shape = RoundedCornerShape(22.dp)
        ) {

            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Text(
                    "MENSAJE",
                    color = PurplePrimary,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp
                )

                Text(
                    notification.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    notification.message,
                    color = TextSecondary,
                    fontSize = 15.sp
                )

                HorizontalDivider(
                    color = SurfaceLight
                )

                Text(
                    "Origen: ${notification.source}",
                    color = GreenAccent,
                    fontSize = 13.sp
                )

                Text(
                    "Deep Link: notifyx://detail",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = PurplePrimary
            )
        ) {
            Text("Volver al inicio")
        }
    }
}
