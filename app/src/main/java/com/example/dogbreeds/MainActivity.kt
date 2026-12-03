package com.example.dogbreeds

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.dogbreeds.di.AppDependencies
import com.example.dogbreeds.ui.DogViewModel
import com.example.dogbreeds.ui.screens.BreedDetailScreen
import com.example.dogbreeds.ui.screens.BreedListScreen
import com.example.dogbreeds.ui.screens.FavoritesScreen
import kotlinx.serialization.Serializable

@Serializable data object BreedListKey : NavKey
@Serializable data class BreedDetailKey(val breedId: Int) : NavKey
@Serializable data object FavoritesKey : NavKey

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                DogBreedsApp()
            }
        }
    }
}

@Composable
fun DogBreedsApp() {
    val viewModel: DogViewModel = viewModel(
        factory = DogViewModel.provideFactory(AppDependencies.repository)
    )
    val backStack = rememberNavBackStack(BreedListKey)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { key ->
            when (key) {
                is BreedListKey -> NavEntry(key) {
                    BreedListScreen(
                        viewModel = viewModel,
                        onBreedClick = { id -> backStack.add(BreedDetailKey(id)) },
                        onNavigateFavorites = { backStack.add(FavoritesKey) }
                    )
                }
                is BreedDetailKey -> NavEntry(key) {
                    BreedDetailScreen(
                        breedId = key.breedId,
                        viewModel = viewModel,
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
                is FavoritesKey -> NavEntry(key) {
                    FavoritesScreen(
                        viewModel = viewModel,
                        onBreedClick = { id -> backStack.add(BreedDetailKey(id)) },
                        onBack = { backStack.removeLastOrNull() }
                    )
                }
                else -> error("Неизвестный маршрут: $key")
            }
        }
    )
}
