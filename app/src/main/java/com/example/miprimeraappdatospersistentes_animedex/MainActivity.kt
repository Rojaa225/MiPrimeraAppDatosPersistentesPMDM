package com.example.miprimeraappdatospersistentes_animedex
//imports
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.miprimeraappdatospersistentes_animedex.data.local.database.AnimeDatabase
import com.example.miprimeraappdatospersistentes_animedex.data.repository.SettingsRepository
import com.example.miprimeraappdatospersistentes_animedex.ui.screen.CatalogScreen
import com.example.miprimeraappdatospersistentes_animedex.ui.screen.DetailScreen
import com.example.miprimeraappdatospersistentes_animedex.ui.screen.SettingsScreen
import com.example.miprimeraappdatospersistentes_animedex.ui.theme.MiPrimeraAppDatosPersistentesAnimeDexTheme
import com.example.miprimeraappdatospersistentes_animedex.ui.viewmodel.CatalogViewModel
import com.example.miprimeraappdatospersistentes_animedex.ui.viewmodel.DetailViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val app = applicationContext
            val database = AnimeDatabase.get(app)
            val settingsRepo = SettingsRepository(app)

            val catalogViewModel: CatalogViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { CatalogViewModel(database.animeDao(), settingsRepo) }
                }
            )

            val settings by catalogViewModel.settings.collectAsStateWithLifecycle()
            val darkTheme = settings.darkTheme || isSystemInDarkTheme()

            MiPrimeraAppDatosPersistentesAnimeDexTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AnimeNavGraph(catalogViewModel, database)
                }
            }
        }
    }
}

@Composable
fun AnimeNavGraph(catalogViewModel: CatalogViewModel, database: AnimeDatabase) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "catalog") {
        composable("catalog") {
            CatalogScreen(
                viewModel = catalogViewModel,
                onNavigateToDetail = { animeId -> navController.navigate("detail/$animeId") },
                onNavigateToSettings = { navController.navigate("settings") }
            )
        }
        composable("settings") {
            SettingsScreen(
                viewModel = catalogViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(
            route = "detail/{animeId}",
            arguments = listOf(navArgument("animeId") { type = NavType.IntType })
        ) { backStackEntry ->
            val animeId = backStackEntry.arguments?.getInt("animeId") ?: 0
            val detailViewModel: DetailViewModel = viewModel(
                factory = viewModelFactory {
                    initializer { DetailViewModel(animeId, database.animeDao()) }
                }
            )
            DetailScreen(
                viewModel = detailViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
