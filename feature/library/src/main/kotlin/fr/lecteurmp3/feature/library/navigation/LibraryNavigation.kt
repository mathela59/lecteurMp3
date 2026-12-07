package fr.lecteurmp3.feature.library.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import fr.lecteurmp3.feature.library.LibraryScreen
import kotlinx.serialization.Serializable

/** Route type-safe de l'onglet « Musique » (GIRA-22). */
@Serializable
data object LibraryRoute

fun NavController.navigateToLibrary(navOptions: NavOptions? = null) = navigate(LibraryRoute, navOptions)

fun NavGraphBuilder.libraryScreen() {
    composable<LibraryRoute> { LibraryScreen() }
}
