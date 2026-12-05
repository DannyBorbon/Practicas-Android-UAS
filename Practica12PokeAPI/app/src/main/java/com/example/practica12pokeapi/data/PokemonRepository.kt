package com.example.practica12pokeapi.data

import com.example.practica12pokeapi.network.RetrofitInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

class PokemonRepository {

    private val api = RetrofitInstance.api

    suspend fun getPokemon(): List<PokemonDetail> =
        withContext(Dispatchers.IO) {

            val response = api.getPokemonList()

            coroutineScope {
                response.results.map { pokemon ->

                    async {
                        api.getPokemonDetail(pokemon.name)
                    }

                }.awaitAll()
            }.sortedBy { it.id }
        }
}
