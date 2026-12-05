package com.example.practica12pokeapi.data

import com.google.gson.annotations.SerializedName

data class PokemonListResponse(
    val results: List<PokemonResult>
)

data class PokemonResult(
    val name: String,
    val url: String
)

data class PokemonDetail(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val sprites: PokemonSprites,
    val types: List<PokemonTypeSlot>,
    val stats: List<PokemonStat>
)

data class PokemonSprites(
    val other: PokemonOtherSprites,
    @SerializedName("front_default")
    val frontDefault: String?
)

data class PokemonOtherSprites(
    @SerializedName("official-artwork")
    val officialArtwork: PokemonOfficialArtwork
)

data class PokemonOfficialArtwork(
    @SerializedName("front_default")
    val frontDefault: String?
)

data class PokemonTypeSlot(
    val slot: Int,
    val type: PokemonType
)

data class PokemonType(
    val name: String
)

data class PokemonStat(
    @SerializedName("base_stat")
    val baseStat: Int,
    val stat: PokemonStatInfo
)

data class PokemonStatInfo(
    val name: String
)
