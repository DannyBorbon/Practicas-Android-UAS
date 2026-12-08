package com.example.lmworld.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lmworld.data.Publicacion
import com.example.lmworld.data.PublicacionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PublicacionViewModel(private val repository: PublicacionRepository) : ViewModel() {
    val publicaciones = repository.publicaciones.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    fun guardar(titulo: String, descripcion: String, fotoUri: String?) {
        viewModelScope.launch {
            repository.insertar(
                Publicacion(
                    titulo = titulo.trim(),
                    descripcion = descripcion.trim(),
                    fotoUri = fotoUri,
                    fecha = System.currentTimeMillis()
                )
            )
        }
    }

    fun eliminar(publicacion: Publicacion) {
        viewModelScope.launch { repository.eliminar(publicacion) }
    }
}
