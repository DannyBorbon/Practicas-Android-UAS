package com.example.practica12pokeapi.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.practica12pokeapi.data.PokemonDetail
import java.util.Locale

private val BackgroundDark = Color(0xFF0B0B12)
private val CardDark = Color(0xFF171722)
private val AccentPurple = Color(0xFF9B7BFF)
private val TextPrimary = Color(0xFFF4F2FA)
private val TextSecondary = Color(0xFFAAA7B8)

@Composable
fun PokemonScreen(
    pokemonViewModel: PokemonViewModel = viewModel()
) {

    val state by pokemonViewModel.uiState
        .collectAsStateWithLifecycle()

    var searchText by remember {
        mutableStateOf("")
    }

    var selectedPokemon by remember {
        mutableStateOf<PokemonDetail?>(null)
    }

    val filteredPokemon = state.pokemon.filter {
        it.name.contains(searchText, ignoreCase = true)
    }

    Scaffold(
        containerColor = BackgroundDark
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "POKÉDEX",
                        color = AccentPurple,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Explora el mundo Pokémon",
                        color = TextPrimary,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = {
                        pokemonViewModel.loadPokemon()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Actualizar",
                        tint = AccentPurple
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            OutlinedTextField(
                value = searchText,
                onValueChange = {
                    searchText = it
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        "Buscar Pokémon...",
                        color = TextSecondary
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Buscar",
                        tint = AccentPurple
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = AccentPurple,
                    unfocusedBorderColor = CardDark,
                    cursorColor = AccentPurple,
                    focusedContainerColor = CardDark,
                    unfocusedContainerColor = CardDark
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Pokémon disponibles",
                color = TextPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            when {

                state.isLoading -> {

                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {

                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            CircularProgressIndicator(
                                color = AccentPurple
                            )

                            Spacer(
                                modifier = Modifier.height(16.dp)
                            )

                            Text(
                                "Cargando Pokémon...",
                                color = TextSecondary
                            )
                        }
                    }
                }

                state.error != null -> {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {

                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Text(
                                text = state.error ?: "Error",
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )

                            Spacer(
                                modifier = Modifier.height(16.dp)
                            )

                            Button(
                                onClick = {
                                    pokemonViewModel.loadPokemon()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AccentPurple
                                )
                            ) {
                                Text("Reintentar")
                            }
                        }
                    }
                }

                filteredPokemon.isEmpty() -> {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No se encontraron Pokémon.",
                            color = TextSecondary
                        )
                    }
                }

                else -> {

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement =
                            Arrangement.spacedBy(14.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(
                            bottom = 24.dp
                        )
                    ) {

                        items(
                            items = filteredPokemon,
                            key = { it.id }
                        ) { pokemon ->

                            PokemonCard(
                                pokemon = pokemon,
                                onClick = {
                                    selectedPokemon = pokemon
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    selectedPokemon?.let { pokemon ->

        PokemonDetailDialog(
            pokemon = pokemon,
            onDismiss = {
                selectedPokemon = null
            }
        )
    }
}

@Composable
fun PokemonCard(
    pokemon: PokemonDetail,
    onClick: () -> Unit
) {

    val imageUrl =
        pokemon.sprites.other.officialArtwork.frontDefault
            ?: pokemon.sprites.frontDefault

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardDark
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "#%03d".format(pokemon.id),
                color = AccentPurple,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.End)
            )

            AsyncImage(
                model = imageUrl,
                contentDescription = pokemon.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(125.dp),
                contentScale = ContentScale.Fit
            )

            Text(
                text = pokemon.name.replaceFirstChar {
                    it.uppercase(Locale.ROOT)
                },
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(9.dp))

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(5.dp)
            ) {

                pokemon.types.take(2).forEach { type ->

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(AccentPurple.copy(alpha = 0.17f))
                            .padding(
                                horizontal = 9.dp,
                                vertical = 5.dp
                            )
                    ) {

                        Text(
                            text = type.type.name.replaceFirstChar {
                                it.uppercase(Locale.ROOT)
                            },
                            color = AccentPurple,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PokemonDetailDialog(
    pokemon: PokemonDetail,
    onDismiss: () -> Unit
) {

    val imageUrl =
        pokemon.sprites.other.officialArtwork.frontDefault
            ?: pokemon.sprites.frontDefault

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardDark,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = pokemon.name.replaceFirstChar {
                    it.uppercase(Locale.ROOT)
                },
                fontWeight = FontWeight.Bold
            )
        },
        text = {

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                AsyncImage(
                    model = imageUrl,
                    contentDescription = pokemon.name,
                    modifier = Modifier
                        .size(170.dp),
                    contentScale = ContentScale.Fit
                )

                Text(
                    text = "#%03d".format(pokemon.id),
                    color = AccentPurple,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Tipos: " +
                            pokemon.types.joinToString {
                                it.type.name
                            },
                    color = TextPrimary
                )

                Text(
                    text = "Altura: ${pokemon.height / 10.0} m",
                    color = TextSecondary
                )

                Text(
                    text = "Peso: ${pokemon.weight / 10.0} kg",
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Estadísticas",
                    color = AccentPurple,
                    fontWeight = FontWeight.Bold
                )

                pokemon.stats.forEach { stat ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement =
                            Arrangement.SpaceBetween
                    ) {

                        Text(
                            text = stat.stat.name
                                .replace("-", " ")
                                .replaceFirstChar {
                                    it.uppercase(Locale.ROOT)
                                },
                            color = TextSecondary
                        )

                        Text(
                            text = stat.baseStat.toString(),
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        confirmButton = {

            TextButton(
                onClick = onDismiss
            ) {

                Text(
                    "Cerrar",
                    color = AccentPurple
                )
            }
        }
    )
}
