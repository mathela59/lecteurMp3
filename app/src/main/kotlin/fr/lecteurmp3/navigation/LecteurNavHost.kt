package fr.lecteurmp3.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import fr.lecteurmp3.feature.audiobooks.navigation.audiobooksScreen
import fr.lecteurmp3.feature.library.navigation.LibraryRoute
import fr.lecteurmp3.feature.library.navigation.libraryScreen
import fr.lecteurmp3.feature.player.navigation.playerScreen
import fr.lecteurmp3.feature.playlists.navigation.playlistsScreen
import fr.lecteurmp3.feature.search.navigation.searchScreen
import fr.lecteurmp3.feature.settings.navigation.settingsScreen

/**
 * Graphe de navigation de l'appli (GIRA-22). Seul `:app` connaît toutes les features :
 * chacune n'expose que sa route et son extension `NavGraphBuilder`.
 * Le retour prédictif est géré par Navigation Compose (animation système activée par
 * `enableOnBackInvokedCallback` dans le manifeste).
 */
@Composable
fun LecteurNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    val onBack: () -> Unit = { navController.popBackStack() }
    NavHost(
        navController = navController,
        startDestination = LibraryRoute,
        modifier = modifier,
    ) {
        libraryScreen()
        audiobooksScreen()
        playlistsScreen()
        searchScreen()
        playerScreen(onBack = onBack)
        settingsScreen(onBack = onBack)
    }
}
