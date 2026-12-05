package com.example.practica11manejoarchivos

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            FileManagerApp()
        }
    }
}

private val BackgroundColor = Color(0xFF101114)
private val CardColor = Color(0xFF1B1D23)
private val AccentColor = Color(0xFF8B7CFF)
private val TextColor = Color(0xFFF1F1F5)
private val SecondaryColor = Color(0xFF9A9BA8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileManagerApp() {

    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context as ComponentActivity

    val scope = rememberCoroutineScope()

    var textInput by remember { mutableStateOf("") }
    var fileContent by remember { mutableStateOf("") }

    var selectedStorage by remember { mutableStateOf("Interno") }

    var statusMessage by remember {
        mutableStateOf("Selecciona una ubicación para comenzar.")
    }

    var filePath by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }

    // Solicitud dinámica de permisos para Android 9 y anteriores
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->

        val granted = permissions.values.all { it }

        statusMessage = if (granted) {
            "Permisos de almacenamiento concedidos."
        } else {
            "Permisos heredados no concedidos. Se utilizará el almacenamiento privado de la aplicación."
        }
    }

    fun requestLegacyPermissions() {

        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {

            val permissions = arrayOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )

            val missingPermissions = permissions.filter {
                ContextCompat.checkSelfPermission(
                    context,
                    it
                ) != PackageManager.PERMISSION_GRANTED
            }

            if (missingPermissions.isNotEmpty()) {
                permissionLauncher.launch(
                    missingPermissions.toTypedArray()
                )
            }
        }
    }

    // Obtiene la carpeta correspondiente
    fun getStorageDirectory(): File? {

        return if (selectedStorage == "Interno") {

            context.filesDir

        } else {

            context.getExternalFilesDir(null)
        }
    }

    // Guarda el archivo utilizando FileOutputStream
    fun saveFile() {

        if (textInput.isBlank()) {
            statusMessage = "Escribe algun texto antes de guardar."
            return
        }

        scope.launch {

            isLoading = true

            try {

                val directory = getStorageDirectory()

                if (directory == null) {
                    throw Exception("Almacenamiento externo no disponible.")
                }

                val result = withContext(Dispatchers.IO) {

                    if (!directory.exists()) {
                        directory.mkdirs()
                    }

                    val file = File(directory, "practica11.txt")

                    FileOutputStream(file, false).use { output ->

                        output.write(textInput.toByteArray(Charsets.UTF_8))
                    }

                    file.absolutePath
                }

                filePath = result

                statusMessage = "Archivo guardado correctamente en $selectedStorage."

                Toast.makeText(
                    context,
                    "Archivo guardado correctamente",
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: Exception) {

                statusMessage = "Error al guardar: ${e.message}"

            } finally {

                isLoading = false
            }
        }
    }

    // Lee el archivo utilizando FileInputStream
    fun readFile() {

        scope.launch {

            isLoading = true

            try {

                val directory = getStorageDirectory()

                if (directory == null) {
                    throw Exception("Almacenamiento externo no disponible.")
                }

                val result = withContext(Dispatchers.IO) {

                    val file = File(directory, "practica11.txt")

                    if (!file.exists()) {
                        throw Exception("El archivo todavía no existe.")
                    }

                    FileInputStream(file).use { input ->

                        input.readBytes().toString(Charsets.UTF_8)
                    }
                }

                fileContent = result

                filePath = "${directory.absolutePath}/practica11.txt"

                statusMessage = "Archivo leído correctamente desde $selectedStorage."

            } catch (e: Exception) {

                statusMessage = "Error al leer: ${e.message}"

            } finally {

                isLoading = false
            }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = AccentColor,
            background = BackgroundColor,
            surface = CardColor,
            onBackground = TextColor,
            onSurface = TextColor
        )
    ) {

        Scaffold(
            containerColor = BackgroundColor
        ) { padding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {

                // ENCABEZADO
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {

                    Text(
                        text = "Practica 11 Manejo de archivos",
                        color = AccentColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp
                    )

                    Text(
                        text = "Manejo de archivos",
                        color = TextColor,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold
                    )

                }

                // SELECTOR DE ALMACENAMIENTO
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = CardColor
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = "Ubicación de almacenamiento",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            RadioButton(
                                selected = selectedStorage == "Interno",
                                onClick = {
                                    selectedStorage = "Interno"
                                    fileContent = ""
                                    filePath = ""
                                    statusMessage = "Almacenamiento interno seleccionado."
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = AccentColor
                                )
                            )

                            Text(
                                text = "Interno",
                                color = TextColor
                            )

                            Spacer(modifier = Modifier.width(15.dp))

                            RadioButton(
                                selected = selectedStorage == "Externo",
                                onClick = {
                                    selectedStorage = "Externo"
                                    fileContent = ""
                                    filePath = ""
                                    statusMessage = "Almacenamiento externo seleccionado."
                                    requestLegacyPermissions()
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = AccentColor
                                )
                            )

                            Text(
                                text = "Externo / SDCard",
                                color = TextColor
                            )
                        }

                        Text(
                            text = if (selectedStorage == "Interno") {
                                "Archivos privados de la aplicación."
                            } else {
                                "Almacenamiento externo privado del emulador."
                            },
                            color = SecondaryColor,
                            fontSize = 12.sp
                        )
                    }
                }

                // EDITOR DE TEXTO
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = CardColor
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = "Editor de texto",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )

                        OutlinedTextField(
                            value = textInput,
                            onValueChange = {
                                textInput = it
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(145.dp),
                            placeholder = {
                                Text("Escribe aquí el contenido del archivo...")
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AccentColor,
                                unfocusedBorderColor = Color.DarkGray,
                                focusedTextColor = TextColor,
                                unfocusedTextColor = TextColor,
                                cursorColor = AccentColor
                            )
                        )

                        Button(
                            onClick = { saveFile() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            enabled = !isLoading,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentColor
                            )
                        ) {

                            Text(
                                text = "Guardar archivo",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = { readFile() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            enabled = !isLoading,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = AccentColor
                            )
                        ) {

                            Text("Leer archivo")
                        }
                    }
                }

                // RESULTADO DE LECTURA
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = CardColor
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = "Contenido del archivo",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    BackgroundColor,
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(14.dp)
                                .defaultMinSize(minHeight = 90.dp)
                        ) {

                            Text(
                                text = if (fileContent.isEmpty()) {
                                    "Contenido aun sin abrir."
                                } else {
                                    fileContent
                                },
                                color = if (fileContent.isEmpty()) {
                                    SecondaryColor
                                } else {
                                    TextColor
                                },
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                // INFORMACIÓN DEL ARCHIVO
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = CardColor
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {

                        Text(
                            text = "Estado de la operación",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )

                        Text(
                            text = statusMessage,
                            color = AccentColor,
                            fontSize = 13.sp
                        )

                        if (filePath.isNotEmpty()) {

                            HorizontalDivider(
                                color = Color.DarkGray
                            )

                            Text(
                                text = "Ruta del archivo:",
                                color = SecondaryColor,
                                fontSize = 12.sp
                            )

                            Text(
                                text = filePath,
                                color = TextColor,
                                fontSize = 11.sp
                            )
                        }

                        if (isLoading) {

                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                color = AccentColor
                            )
                        }
                    }
                }

                // PIE DE PANTALLA
                Text(
                    text = "PRÁCTICA 11 • ANDROID STORAGE",
                    modifier = Modifier.fillMaxWidth(),
                    color = SecondaryColor,
                    fontSize = 11.sp,
                    letterSpacing = 1.5.sp
                )
            }
        }
    }
}
