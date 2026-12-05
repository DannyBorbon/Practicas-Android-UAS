package com.example.practica12pokeapi.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica12pokeapi.data.PokemonDetail
import com.example.practica12pokeapi.data.PokemonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PokemonUiState(
    val pokemon: List<PokemonDetail> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class PokemonViewModel : ViewModel() {

    private val repository = PokemonRepository()

    private val _uiState = MutableStateFlow(
        PokemonUiState(isLoading = true)
    )

    val uiState: StateFlow<PokemonUiState> =
        _uiState.asStateFlow()

    init {
        loadPokemon()
    }

    fun loadPokemon() {

        viewModelScope.launch {

            _uiState.value = PokemonUiState(
                isLoading = true
            )

            try {

                val result = repository.getPokemon()

                _uiState.value = PokemonUiState(
                    pokemon = result,
                    isLoading = false
                )

            } catch (e: Exception) {

                _uiState.value = PokemonUiState(
                    isLoading = false,
                    error = e.localizedMessage
                        ?: "No se pudo conectar con la API"
                )
            }
        }
    }
}
