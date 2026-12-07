package fr.lecteurmp3.feature.audiobooks.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import fr.lecteurmp3.feature.audiobooks.AudiobooksScreen
import kotlinx.serialization.Serializable

/** Route type-safe de l'onglet « Livres » (GIRA-22). */
@Serializable
data object AudiobooksRoute

fun NavController.navigateToAudiobooks(navOptions: NavOptions? = null) = navigate(AudiobooksRoute, navOptions)

fun NavGraphBuilder.audiobooksScreen() {
    composable<AudiobooksRoute> { AudiobooksScreen() }
}
