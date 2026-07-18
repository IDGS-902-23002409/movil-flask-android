package com.example.biblioteca.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.biblioteca.ui.screens.AddScreen
import com.example.biblioteca.ui.screens.EditScreen
import com.example.biblioteca.ui.screens.HomeScreen
import com.example.biblioteca.ui.viewmodel.LibroViewModel

/**
 * Rutas de navegación de la aplicación.
 */
object Rutas {
    const val HOME = "home"
    const val ADD = "add"
    const val EDIT = "edit/{libroId}"

    fun editar(libroId: Int) = "edit/$libroId"
}

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    viewModel: LibroViewModel = viewModel()
) {
    NavHost(
        navController = navController,
        startDestination = Rutas.HOME
    ) {
        composable(Rutas.HOME) {
            HomeScreen(
                viewModel = viewModel,
                onAgregarClick = { navController.navigate(Rutas.ADD) },
                onEditarClick = { libroId -> navController.navigate(Rutas.editar(libroId)) }
            )
        }

        composable(Rutas.ADD) {
            AddScreen(
                viewModel = viewModel,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(
            route = Rutas.EDIT,
            arguments = listOf(navArgument("libroId") { type = NavType.IntType })
        ) { backStackEntry ->
            val libroId = backStackEntry.arguments?.getInt("libroId") ?: 0
            EditScreen(
                libroId = libroId,
                viewModel = viewModel,
                onVolver = { navController.popBackStack() }
            )
        }
    }
}
