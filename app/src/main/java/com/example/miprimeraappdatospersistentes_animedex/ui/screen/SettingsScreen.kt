package com.example.miprimeraappdatospersistentes_animedex.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.miprimeraappdatospersistentes_animedex.data.repository.SortOrder
import com.example.miprimeraappdatospersistentes_animedex.ui.viewmodel.CatalogViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: CatalogViewModel,
    onNavigateBack: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajustes") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Sort Order
            Text("Ordenar por", style = MaterialTheme.typography.titleMedium)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SortOrder.entries.forEach { order ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = settings.sort == order,
                            onClick = { viewModel.setSort(order) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(order.name)
                    }
                }
            }

            HorizontalDivider()

            // Min Score
            Text("Puntuación mínima: ${settings.minScore}", style = MaterialTheme.typography.titleMedium)
            Slider(
                value = settings.minScore,
                onValueChange = { viewModel.setMinScore(it) },
                valueRange = 0f..10f,
                steps = 19
            )

            HorizontalDivider()

            // Dark Theme
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Tema oscuro", style = MaterialTheme.typography.titleMedium)
                Switch(
                    checked = settings.darkTheme,
                    onCheckedChange = { viewModel.setDarkTheme(it) }
                )
            }
        }
    }
}
