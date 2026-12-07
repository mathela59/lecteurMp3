package fr.lecteurmp3.feature.player.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import fr.lecteurmp3.feature.player.PlayerScreen
import kotlinx.serialization.Serializable

/** Route type-safe de l'écran plein écran « Lecteur », ouvert par-dessus les onglets (GIRA-22). */
@Serializable
data object PlayerRoute

fun NavController.navigateToPlayer(navOptions: NavOptions? = null) = navigate(PlayerRoute, navOptions)

fun NavGraphBuilder.playerScreen(onBack: () -> Unit) {
    composable<PlayerRoute> { PlayerScreen(onBack = onBack) }
}
