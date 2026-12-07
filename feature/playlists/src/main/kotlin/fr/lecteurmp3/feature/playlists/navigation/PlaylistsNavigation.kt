package fr.lecteurmp3.feature.playlists.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import fr.lecteurmp3.feature.playlists.PlaylistsScreen
import kotlinx.serialization.Serializable

/** Route type-safe de l'onglet « Playlists » (GIRA-22). */
@Serializable
data object PlaylistsRoute

fun NavController.navigateToPlaylists(navOptions: NavOptions? = null) = navigate(PlaylistsRoute, navOptions)

fun NavGraphBuilder.playlistsScreen() {
    composable<PlaylistsRoute> { PlaylistsScreen() }
}
