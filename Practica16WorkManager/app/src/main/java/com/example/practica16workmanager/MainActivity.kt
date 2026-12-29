package com.example.practica16workmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.compose.runtime.livedata.observeAsState
import com.example.practica16workmanager.workers.DownloadWorker

private const val WORK_NAME = "download_work"

private val Background = Color(0xFF101116)
private val SurfaceDark = Color(0xFF1B1D27)
private val Purple = Color(0xFF9B7BFF)
private val Green = Color(0xFF4ADE80)
private val SecondaryText = Color(0xFF9CA3AF)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            WorkManagerApp()
        }
    }
}

@Composable
fun WorkManagerApp() {

    val context = androidx.compose.ui.platform.LocalContext.current

    val workManager = remember {
        WorkManager.getInstance(context)
    }

    val workInfosLiveData = remember {
        workManager.getWorkInfosForUniqueWorkLiveData(WORK_NAME)
    }

    val workInfos by workInfosLiveData.observeAsState(initial = emptyList())

    // Obtener el trabajo más reciente
    val workInfo = workInfos.firstOrNull()

    // Estado inicial: IDLE si no existe trabajo
    val status = workInfo?.state

    val displayStatus = status?.name ?: "IDLE"

    // Obtener progreso
    val progress = workInfo
        ?.progress
        ?.getInt("PROGRESS", 0) ?: 0

    val animatedProgress by animateFloatAsState(
        targetValue = progress / 100f,
        label = "progress"
    )

    // Detectar si existe un trabajo activo
    val isRunning =
        status == WorkInfo.State.RUNNING ||
                status == WorkInfo.State.ENQUEUED ||
                status == WorkInfo.State.BLOCKED

    // Restricciones del sistema
    val constraints = remember {

        Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Purple,
            background = Background,
            surface = SurfaceDark
        )
    ) {

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Background
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {

                // HEADER
                Column {

                    Text(
                        text = "WORKMANAGER",
                        color = Purple,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Background Tasks",
                        color = Color.White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Administración de tareas en segundo plano",
                        color = SecondaryText,
                        fontSize = 13.sp
                    )
                }

                // STATUS CARD
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = SurfaceDark
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Text(
                                text = "Estado de ejecución",
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )

                            StatusBadge(status)
                        }

                        Text(
                            text = displayStatus,
                            color = when (status) {
                                WorkInfo.State.SUCCEEDED -> Green
                                WorkInfo.State.RUNNING -> Purple
                                WorkInfo.State.FAILED -> Color.Red
                                WorkInfo.State.CANCELLED -> Color.Gray
                                WorkInfo.State.ENQUEUED -> Color(0xFFFFC857)
                                WorkInfo.State.BLOCKED -> Color(0xFFFFC857)
                                null -> SecondaryText
                            },
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )

                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(9.dp),
                            color = Purple,
                            trackColor = Color(0xFF343443)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {

                            Text(
                                text = "Progreso",
                                color = SecondaryText
                            )

                            Text(
                                text = "$progress%",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (status == WorkInfo.State.SUCCEEDED) {

                            Text(
                                text = workInfo?.outputData
                                    ?.getString("MESSAGE")
                                    ?: "Tarea completada",
                                color = Green,
                                fontSize = 13.sp
                            )
                        }

                        if (status == WorkInfo.State.FAILED) {

                            Text(
                                text = workInfo?.outputData
                                    ?.getString("ERROR")
                                    ?: "Ocurrió un error",
                                color = Color.Red,
                                fontSize = 13.sp
                            )
                        }

                        if (status == WorkInfo.State.BLOCKED) {

                            Text(
                                text = "Esperando que terminen las tareas dependientes.",
                                color = Color(0xFFFFC857),
                                fontSize = 12.sp
                            )
                        }

                        if (status == WorkInfo.State.ENQUEUED) {

                            Text(
                                text = "Trabajo programado. Esperando condiciones del sistema.",
                                color = Color(0xFFFFC857),
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // CONSTRAINTS
                Text(
                    text = "RESTRICCIONES DEL SISTEMA",
                    color = SecondaryText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                ConstraintCard(
                    title = "Conexión a Internet",
                    description = "Requiere una conexión activa",
                    icon = "NETWORK"
                )

                ConstraintCard(
                    title = "Estado de batería",
                    description = "La batería no debe estar baja",
                    icon = "BATTERY"
                )

                Spacer(modifier = Modifier.weight(1f))

                // START BUTTON
                Button(
                    onClick = {

                        val request =
                            OneTimeWorkRequestBuilder<DownloadWorker>()
                                .setConstraints(constraints)
                                .addTag("download_task")
                                .build()

                        workManager.enqueueUniqueWork(
                            WORK_NAME,
                            ExistingWorkPolicy.REPLACE,
                            request
                        )
                    },
                    enabled = !isRunning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Purple,
                        disabledContainerColor = Color(0xFF45404F)
                    )
                ) {

                    Text(
                        text = "INICIAR TAREA",
                        fontWeight = FontWeight.Bold
                    )
                }

                // CANCEL BUTTON
                OutlinedButton(
                    onClick = {
                        workManager.cancelUniqueWork(WORK_NAME)
                    },
                    enabled = isRunning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {

                    Text("CANCELAR TAREA")
                }

                Text(
                    text = "ANDROID • JETPACK COMPOSE • WORKMANAGER",
                    color = SecondaryText,
                    fontSize = 10.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
fun StatusBadge(status: WorkInfo.State?) {

    val color = when (status) {

        WorkInfo.State.SUCCEEDED -> Green
        WorkInfo.State.RUNNING -> Purple
        WorkInfo.State.FAILED -> Color.Red
        WorkInfo.State.CANCELLED -> Color.Gray

        WorkInfo.State.ENQUEUED,
        WorkInfo.State.BLOCKED -> Color(0xFFFFC857)

        null -> Color.Gray
    }

    val label = when (status) {

        WorkInfo.State.SUCCEEDED -> "COMPLETADO"
        WorkInfo.State.RUNNING -> "EJECUTANDO"
        WorkInfo.State.ENQUEUED -> "EN COLA"
        WorkInfo.State.BLOCKED -> "BLOQUEADO"
        WorkInfo.State.FAILED -> "ERROR"
        WorkInfo.State.CANCELLED -> "CANCELADO"

        null -> "SIN TAREA"
    }

    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(50.dp)
    ) {

        Text(
            text = label,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 7.dp
            )
        )
    }
}

@Composable
fun ConstraintCard(
    title: String,
    description: String,
    icon: String
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceDark
        ),
        shape = RoundedCornerShape(16.dp)
    ) {

        Row(
            modifier = Modifier.padding(17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = if (icon == "NETWORK") "🌐" else "🔋",
                fontSize = 25.sp
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = description,
                    color = SecondaryText,
                    fontSize = 11.sp
                )
            }

            Text(
                text = "ACTIVO",
                color = Green,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
