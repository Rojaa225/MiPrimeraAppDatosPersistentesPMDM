package com.example.miprimeraappdatospersistentes_animedex.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.miprimeraappdatospersistentes_animedex.data.local.dao.CharacterWithVoice
import com.example.miprimeraappdatospersistentes_animedex.ui.viewmodel.DetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    viewModel: DetailViewModel,
    onNavigateBack: () -> Unit
) {
    val detail by viewModel.animeDetail.collectAsStateWithLifecycle()
    val characters by viewModel.characters.collectAsStateWithLifecycle()
    val studio by viewModel.studio.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(detail?.anime?.title ?: "Detalle") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        val anime = detail?.anime
        val genres = detail?.genres.orEmpty()

        if (anime == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AsyncImage(
                            model = anime.imageUrl,
                            contentDescription = anime.title,
                            modifier = Modifier
                                .width(120.dp)
                                .height(170.dp),
                            contentScale = ContentScale.Crop
                        )
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(anime.title, style = MaterialTheme.typography.titleLarge)
                            Text("Rank: #${anime.rank}", style = MaterialTheme.typography.bodyMedium)
                            Text("Score: ${anime.score}", style = MaterialTheme.typography.bodyMedium)
                            Text("Type: ${anime.type}", style = MaterialTheme.typography.bodyMedium)
                            Text("Episodes: ${anime.episodes ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)
                            studio?.name?.let {
                                Text("Estudio: $it", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                // Genres Chips
                if (genres.isNotEmpty()) {
                    item {
                        Text("Géneros", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            genres.forEach { genre ->
                                AssistChip(
                                    onClick = {},
                                    label = { Text(genre.name) }
                                )
                            }
                        }
                    }
                }

                // Synopsis
                item {
                    Text("Sinopsis", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = anime.synopsis ?: "Sin sinopsis disponible.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // Main Characters
                if (characters.isNotEmpty()) {
                    item {
                        Text("Personajes principales", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    items(characters) { char ->
                        CharacterRow(character = char)
                    }
                }
            }
        }
    }
}

@Composable
fun CharacterRow(character: CharacterWithVoice) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = character.imageUrl,
                contentDescription = character.name,
                modifier = Modifier
                    .width(60.dp)
                    .height(80.dp),
                contentScale = ContentScale.Crop
            )
            Column {
                Text(
                    text = character.name ?: "Desconocido",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "Rol: ${character.role}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "CV: ${character.voiceActor ?: "No asignado"}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
