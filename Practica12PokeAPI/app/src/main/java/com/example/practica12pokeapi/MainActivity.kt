package com.example.practica12pokeapi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.practica12pokeapi.ui.theme.PokemonScreen
import com.example.practica12pokeapi.ui.theme.Practica12PokeAPITheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Practica12PokeAPITheme {
                PokemonScreen()
            }
        }
    }
}
