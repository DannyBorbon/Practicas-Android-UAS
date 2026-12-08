# LMWorld

Mini-Proyecto 3 – Red Social Local para Android.

## Tecnologías
- Kotlin
- Jetpack Compose y Material 3
- Arquitectura MVVM
- Room (Entity, DAO, Database)
- Photo Picker de Android
- Intent de cámara mediante Activity Result API y FileProvider
- Coil 3 para cargar fotografías

## Funcionalidades
- Crear publicaciones con título y descripción.
- Fecha y hora automáticas.
- Tomar una fotografía con la cámara.
- Seleccionar una fotografía desde la galería.
- Persistir publicaciones localmente con Room.
- Feed ordenado de más reciente a más antigua.
- Eliminar publicaciones.

## Requisitos
- Android Studio
- JDK 17
- Android SDK 36
- Gradle sincronizado desde Android Studio

## Ejecutar
1. Abrir la carpeta del proyecto en Android Studio.
2. Esperar la sincronización de Gradle.
3. Ejecutar la configuración `app` en un emulador o dispositivo.
4. Crear publicaciones y reiniciar la app para comprobar la persistencia.

## Nota sobre permisos
El selector de fotos del sistema no requiere permiso de almacenamiento. La captura usa una aplicación de cámara externa mediante `TakePicture` y un URI temporal proporcionado por FileProvider; por ello no se solicita el permiso CAMERA dentro de esta app.

## Evidencia
Evidencia adjuntada al archivo PDF con imagenes y enlaces a github y video demostrativo.
