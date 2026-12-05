package com.example.practica13motionsense

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.sqrt

private val BackgroundDark = Color(0xFF090D18)
private val SurfaceDark = Color(0xFF141B2B)
private val TextPrimary = Color(0xFFF1F5F9)
private val TextSecondary = Color(0xFF8995AA)

private val AxisXColor = Color(0xFFFB7185)
private val AxisYColor = Color(0xFF34D399)
private val AxisZColor = Color(0xFF60A5FA)
private val AccentColor = Color(0xFF8B5CF6)
private val ShakeColor = Color(0xFFF59E0B)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = android.graphics.Color.rgb(9, 13, 24)
        window.navigationBarColor = android.graphics.Color.rgb(9, 13, 24)

        setContent {
            MotionSenseApp()
        }
    }
}

@Composable
fun MotionSenseApp() {

    val context = androidx.compose.ui.platform.LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }

    val accelerometer = remember {
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    var x by remember { mutableFloatStateOf(0f) }
    var y by remember { mutableFloatStateOf(0f) }
    var z by remember { mutableFloatStateOf(0f) }

    var magnitude by remember { mutableFloatStateOf(0f) }
    var shakeDetected by remember { mutableStateOf(false) }
    var shakeCount by remember { mutableIntStateOf(0) }

    var sensorAvailable by remember {
        mutableStateOf(accelerometer != null)
    }

    // Reinicia el mensaje visual después de una sacudida.
    LaunchedEffect(shakeCount) {
        if (shakeCount > 0) {
            shakeDetected = true
            delay(1000)
            shakeDetected = false
        }
    }

    DisposableEffect(sensorManager, accelerometer, lifecycleOwner) {

        val sensorThread = HandlerThread("MotionSensorThread")
        sensorThread.start()

        val sensorHandler = Handler(sensorThread.looper)
        val mainHandler = Handler(Looper.getMainLooper())

        var lastShakeTime = 0L

        val listener = object : SensorEventListener {

            override fun onSensorChanged(event: SensorEvent?) {

                if (event == null) return

                val currentX = event.values[0]
                val currentY = event.values[1]
                val currentZ = event.values[2]

                // Magnitud del vector de aceleración.
                val acceleration = sqrt(
                    currentX * currentX +
                            currentY * currentY +
                            currentZ * currentZ
                )

                // Se elimina aproximadamente la gravedad terrestre.
                val accelerationChange = abs(
                    acceleration - SensorManager.GRAVITY_EARTH
                )

                val currentTime = SystemClock.elapsedRealtime()

                // Umbral de detección y tiempo de enfriamiento.
                val isShake =
                    accelerationChange > 12f &&
                            currentTime - lastShakeTime > 900L

                if (isShake) {
                    lastShakeTime = currentTime
                }

                // Actualizamos Compose desde el hilo principal.
                mainHandler.post {

                    x = currentX
                    y = currentY
                    z = currentZ
                    magnitude = acceleration

                    if (isShake) {
                        shakeCount++
                        shakeDetected = true
                    }
                }
            }

            override fun onAccuracyChanged(
                sensor: Sensor?,
                accuracy: Int
            ) {
                // No necesitamos modificar la interfaz aquí.
            }
        }

        var registered = false

        fun registerSensor() {
            if (!registered && accelerometer != null) {
                registered = sensorManager.registerListener(
                    listener,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_GAME,
                    sensorHandler
                )
            }
        }

        fun unregisterSensor() {
            if (registered) {
                sensorManager.unregisterListener(listener)
                registered = false
            }
        }

        val observer = LifecycleEventObserver { _, event ->

            when (event) {

                Lifecycle.Event.ON_RESUME -> registerSensor()

                Lifecycle.Event.ON_PAUSE -> unregisterSensor()

                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        if (lifecycleOwner.lifecycle.currentState
                .isAtLeast(Lifecycle.State.RESUMED)
        ) {
            registerSensor()
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            unregisterSensor()
            sensorThread.quitSafely()
        }
    }

    val backgroundColor by animateColorAsState(
        targetValue = if (shakeDetected) {
            Color(0xFF33220A)
        } else {
            BackgroundDark
        },
        label = "background"
    )

    val pulseScale by animateFloatAsState(
        targetValue = if (shakeDetected) 1.12f else 1f,
        label = "pulse"
    )

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = BackgroundDark,
            surface = SurfaceDark,
            primary = AccentColor
        )
    ) {

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = backgroundColor
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(backgroundColor)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp)
                    .padding(top = 22.dp, bottom = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // ENCABEZADO
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "MOTIONSENSE",
                            color = TextPrimary,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "REAL-TIME MOTION MONITOR",
                            color = TextSecondary,
                            fontSize = 10.sp,
                            letterSpacing = 2.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                if (sensorAvailable) AxisYColor
                                else AxisXColor,
                                CircleShape
                            )
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))

                // ESTADO DEL SENSOR
                Text(
                    text = "ACCELEROMETER",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (!sensorAvailable) {
                        "Sensor no disponible"
                    } else if (shakeDetected) {
                        "¡SACUDIDA DETECTADA!"
                    } else {
                        "Sistema monitoreando"
                    },
                    color = if (shakeDetected) ShakeColor else TextPrimary,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(24.dp))

                // EJES CARTESIANOS
                Text(
                    text = "LECTURAS DE LOS EJES",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                AxisCard(
                    axis = "X",
                    description = "Movimiento horizontal",
                    value = x,
                    color = AxisXColor
                )

                Spacer(modifier = Modifier.height(10.dp))

                AxisCard(
                    axis = "Y",
                    description = "Movimiento vertical",
                    value = y,
                    color = AxisYColor
                )

                Spacer(modifier = Modifier.height(10.dp))

                AxisCard(
                    axis = "Z",
                    description = "Profundidad",
                    value = z,
                    color = AxisZColor
                )

                Spacer(modifier = Modifier.height(22.dp))

                // MAGNITUD VECTORIAL
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = SurfaceDark
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {

                        Text(
                            text = "MAGNITUD VECTORIAL",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            letterSpacing = 1.5.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.Bottom
                        ) {

                            Text(
                                text = "%.2f".format(
                                    java.util.Locale.US,
                                    magnitude
                                ),
                                color = TextPrimary,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = "m/s²",
                                color = AccentColor,
                                fontSize = 15.sp,
                                modifier = Modifier.padding(bottom = 5.dp)
                            )
                        }

                        Text(
                            text = "Umbral de sacudida: 12.0 m/s² de variación",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // DETECTOR DE SACUDIDAS
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(pulseScale),
                    colors = CardDefaults.cardColors(
                        containerColor = if (shakeDetected) {
                            Color(0xFF51320D)
                        } else {
                            SurfaceDark
                        }
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(
                                    if (shakeDetected) ShakeColor
                                    else AccentColor.copy(alpha = 0.2f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {

                            Text(
                                text = "↯",
                                fontSize = 28.sp,
                                color = if (shakeDetected) {
                                    BackgroundDark
                                } else {
                                    AccentColor
                                }
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {

                            Text(
                                text = if (shakeDetected) {
                                    "¡Movimiento brusco!"
                                } else {
                                    "Detector de Shake"
                                },
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )

                            Text(
                                text = if (shakeDetected) {
                                    "Sacudida reconocida correctamente"
                                } else {
                                    "Sacude el dispositivo para probar"
                                },
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.End
                        ) {

                            Text(
                                text = "$shakeCount",
                                color = ShakeColor,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "EVENTOS",
                                color = TextSecondary,
                                fontSize = 9.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = if (sensorAvailable) {
                        "SENSOR ACTIVO  •  ACTUALIZACIÓN EN TIEMPO REAL"
                    } else {
                        "NO SE ENCONTRÓ UN ACELERÓMETRO"
                    },
                    color = TextSecondary,
                    fontSize = 9.sp,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}

@Composable
fun AxisCard(
    axis: String,
    description: String,
    value: Float,
    color: Color
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceDark
        ),
        shape = RoundedCornerShape(18.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        color.copy(alpha = 0.15f),
                        RoundedCornerShape(13.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = axis,
                    color = color,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "Eje $axis",
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )

                Text(
                    text = description,
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {

                Text(
                    text = "%.2f".format(
                        java.util.Locale.US,
                        value
                    ),
                    color = color,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "m/s²",
                    color = TextSecondary,
                    fontSize = 10.sp
                )
            }
        }
    }
}