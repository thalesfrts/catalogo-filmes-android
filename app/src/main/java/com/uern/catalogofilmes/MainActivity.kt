package com.uern.catalogofilmes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.uern.catalogofilmes.ui.screens.FavoritesScreen
import com.uern.catalogofilmes.ui.screens.HomeScreen
import com.uern.catalogofilmes.ui.screens.MovieDetailScreen
import com.uern.catalogofilmes.ui.screens.MovieListScreen
import com.uern.catalogofilmes.ui.theme.CatalogoFilmesTheme
import com.uern.catalogofilmes.viewmodel.MovieViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CatalogoFilmesTheme {
                CatalogoFilmesApp()
            }
        }
    }
}

@Composable
fun CatalogoFilmesApp(movieViewModel: MovieViewModel = viewModel()) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                viewModel = movieViewModel,
                onNavigateToMovies = { navController.navigate("movies") },
                onNavigateToFavorites = { navController.navigate("favorites") }
            )
        }

        composable("movies") {
            MovieListScreen(
                viewModel = movieViewModel,
                onBack = { navController.popBackStack() },
                onMovieClick = { imdbId -> navController.navigate("details/$imdbId") }
            )
        }

        composable(
            route = "details/{imdbId}",
            arguments = listOf(navArgument("imdbId") { type = NavType.StringType })
        ) { backStackEntry ->
            val imdbId = backStackEntry.arguments?.getString("imdbId") ?: return@composable
            MovieDetailScreen(
                imdbId = imdbId,
                viewModel = movieViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable("favorites") {
            FavoritesScreen(
                viewModel = movieViewModel,
                onBack = { navController.popBackStack() },
                onMovieClick = { imdbId -> navController.navigate("details/$imdbId") }
            )
        }
    }
}
