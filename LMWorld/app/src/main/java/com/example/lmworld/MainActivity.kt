package com.example.lmworld

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import coil3.compose.AsyncImage
import com.example.lmworld.data.AppDatabase
import com.example.lmworld.data.Publicacion
import com.example.lmworld.data.PublicacionRepository
import com.example.lmworld.ui.LMWorldTheme
import com.example.lmworld.viewmodel.PublicacionViewModel
import com.example.lmworld.viewmodel.PublicacionViewModelFactory
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val publicationViewModel: PublicacionViewModel by viewModels {
        PublicacionViewModelFactory(
            PublicacionRepository(AppDatabase.getDatabase(applicationContext).publicacionDao())
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LMWorldTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    LMWorldApp(publicationViewModel)
                }
            }
        }
    }
}

@Composable
private fun LMWorldApp(vm: PublicacionViewModel) {
    var showComposer by remember { mutableStateOf(false) }
    val posts by vm.publicaciones.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().background(Color(0xFF080D13))
                    .padding(horizontal = 18.dp, vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(38.dp).clip(CircleShape).background(Color(0xFF35A7FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Public, contentDescription = null, tint = Color(0xFF001D33))
                }
                Spacer(Modifier.width(11.dp))
                Column {
                    Text("LMWorld", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text("Tu comunidad, tus momentos", fontSize = 11.sp, color = Color(0xFF91A0AF))
                }
                Spacer(Modifier.weight(1f))
                Text("${posts.size} posts", color = Color(0xFF91A0AF), fontSize = 12.sp)
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showComposer = true },
                containerColor = Color(0xFF35A7FF),
                contentColor = Color(0xFF001D33)
            ) { Icon(Icons.Default.Add, contentDescription = "Crear publicación") }
        },
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF111923)) {
                NavigationBarItem(
                    selected = !showComposer,
                    onClick = { showComposer = false },
                    icon = { Icon(Icons.Default.Public, contentDescription = null) },
                    label = { Text("Inicio") }
                )
                NavigationBarItem(
                    selected = showComposer,
                    onClick = { showComposer = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    label = { Text("Publicar") }
                )
            }
        }
    ) { padding ->
        if (showComposer) {
            CreatePostScreen(
                modifier = Modifier.padding(padding),
                onBack = { showComposer = false },
                onPublish = { title, description, image ->
                    vm.guardar(title, description, image)
                    showComposer = false
                }
            )
        } else {
            FeedScreen(
                modifier = Modifier.padding(padding),
                posts = posts,
                onDelete = vm::eliminar
            )
        }
    }
}

@Composable
private fun FeedScreen(
    modifier: Modifier = Modifier,
    posts: List<Publicacion>,
    onDelete: (Publicacion) -> Unit
) {
    if (posts.isEmpty()) {
        Column(
            modifier = modifier.fillMaxSize().padding(30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(82.dp).clip(CircleShape).background(Color(0xFF14283A)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Public, null, tint = Color(0xFF35A7FF), modifier = Modifier.size(38.dp))
            }
            Spacer(Modifier.height(18.dp))
            Text("Tu mundo comienza aquí", fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(7.dp))
            Text(
                "Todavía no hay publicaciones. Comparte una fotografía y cuéntale algo a tu comunidad.",
                color = Color(0xFF91A0AF),
                lineHeight = 21.sp
            )
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Explora tu comunidad", fontSize = 19.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 5.dp))
            }
            items(posts, key = { it.id }) { post ->
                PostCard(post = post, onDelete = { onDelete(post) })
            }
        }
    }
}

@Composable
private fun PostCard(post: Publicacion, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF111923)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF202D3A))
    ) {
        Column(Modifier.padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(42.dp).clip(CircleShape).background(Color(0xFF1C4261)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("LM", color = Color(0xFF8BCBFF), fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Usuario LMWorld", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text(formatDate(post.fecha), color = Color(0xFF91A0AF), fontSize = 11.sp)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Eliminar publicación",
                        tint = Color(0xFF91A0AF))
                }
            }
            Spacer(Modifier.height(13.dp))
            Text(post.titulo, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.height(6.dp))
            Text(post.descripcion, color = Color(0xFFD0D8E0), fontSize = 14.sp, lineHeight = 21.sp)
            if (!post.fotoUri.isNullOrBlank()) {
                Spacer(Modifier.height(13.dp))
                AsyncImage(
                    model = Uri.parse(post.fotoUri),
                    contentDescription = "Fotografía de la publicación",
                    modifier = Modifier.fillMaxWidth().heightIn(min = 150.dp, max = 340.dp)
                        .clip(RoundedCornerShape(15.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFF263442))
            Spacer(Modifier.height(9.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Public, null, tint = Color(0xFF35A7FF), modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Compartido con la comunidad local", color = Color(0xFF91A0AF), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun CreatePostScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onPublish: (String, String, String?) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Algunos proveedores conceden acceso temporal; se conserva la URI igualmente.
            }
            imageUri = uri
            error = null
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            imageUri = cameraUri
            error = null
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Regresar") }
            Text("Crear publicación", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; error = null },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Título") },
                placeholder = { Text("¿Qué quieres compartir?") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                shape = RoundedCornerShape(15.dp)
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it; error = null },
                modifier = Modifier.fillMaxWidth().weight(0.34f, fill = false).heightIn(min = 120.dp, max = 190.dp),
                label = { Text("Descripción") },
                placeholder = { Text("Escribe los detalles de tu publicación...") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                shape = RoundedCornerShape(15.dp)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Fotografía", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text("Fecha: ${formatDate(System.currentTimeMillis())}", color = Color(0xFF91A0AF), fontSize = 11.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        try {
                            val dir = File(context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES), "")
                            if (!dir.exists()) dir.mkdirs()
                            val file = File(dir, "lmworld_${System.currentTimeMillis()}.jpg")
                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                            cameraUri = uri
                            cameraLauncher.launch(uri)
                        } catch (e: Exception) {
                            error = "No se pudo abrir la cámara. Intenta seleccionar una imagen."
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CameraAlt, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Cámara")
                }
                OutlinedButton(
                    onClick = {
                        galleryLauncher.launch(
                            androidx.activity.result.PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Image, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Galería")
                }
            }
            if (imageUri != null) {
                Box {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = "Vista previa de la fotografía",
                        modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                    TextButton(
                        onClick = { imageUri = null },
                        modifier = Modifier.align(Alignment.TopEnd).padding(5.dp)
                    ) { Text("Quitar", color = Color.White) }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxWidth().height(125.dp).clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF111923)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Image, null, tint = Color(0xFF6E8192), modifier = Modifier.size(30.dp))
                        Text("Agrega una fotografía", color = Color(0xFF91A0AF), fontSize = 12.sp)
                    }
                }
            }
            if (error != null) {
                Text(error!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }
        }
        Button(
            onClick = {
                if (title.isBlank() || description.isBlank() || imageUri == null) {
                    error = "Completa el título, la descripción y agrega una fotografía."
                } else {
                    onPublish(title, description, imageUri?.toString())
                }
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp).height(52.dp),
            shape = RoundedCornerShape(15.dp)
        ) {
            Icon(Icons.Default.Send, null)
            Spacer(Modifier.width(8.dp))
            Text("Publicar en LMWorld", fontWeight = FontWeight.Bold)
        }
    }
}

private fun formatDate(timestamp: Long): String {
    return SimpleDateFormat("dd MMM yyyy · HH:mm", Locale("es", "MX")).format(Date(timestamp))
}
