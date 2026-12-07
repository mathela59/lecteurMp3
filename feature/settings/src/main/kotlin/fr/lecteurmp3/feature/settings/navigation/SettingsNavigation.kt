package fr.lecteurmp3.feature.settings.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import fr.lecteurmp3.feature.settings.SettingsScreen
import kotlinx.serialization.Serializable

/** Route type-safe de l'écran plein écran « Réglages », ouvert par-dessus les onglets (GIRA-22). */
@Serializable
data object SettingsRoute

fun NavController.navigateToSettings(navOptions: NavOptions? = null) = navigate(SettingsRoute, navOptions)

fun NavGraphBuilder.settingsScreen(onBack: () -> Unit) {
    composable<SettingsRoute> { SettingsScreen(onBack = onBack) }
}
