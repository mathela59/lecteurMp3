package fr.lecteurmp3.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import fr.lecteurmp3.R
import fr.lecteurmp3.core.ui.icon.LecteurIcons
import fr.lecteurmp3.feature.player.navigation.navigateToPlayer
import fr.lecteurmp3.feature.settings.navigation.navigateToSettings
import fr.lecteurmp3.navigation.LecteurNavHost
import fr.lecteurmp3.navigation.TopLevelDestination

/**
 * Coquille de l'appli : barre du haut et barre de navigation sur les 4 onglets,
 * masquées sur les écrans plein écran (Lecteur, Réglages) qui ont leur propre barre.
 *
 * Insets (GIRA-23) : `contentWindowInsets = 0` — les barres gèrent les barres système,
 * et chaque écran gère les insets restants (`EmptyScreenContent`, Scaffold des écrans plein écran).
 */
@Composable
fun LecteurApp(navController: NavHostController = rememberNavController()) {
    val currentDestination = navController.currentBackStackEntryAsState().value?.destination
    val currentTab = TopLevelDestination.entries.firstOrNull { currentDestination.isOn(it) }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            if (currentTab != null) {
                LecteurTopBar(
                    title = stringResource(currentTab.labelRes),
                    onPlayerClick = { navController.navigateToPlayer() },
                    onSettingsClick = { navController.navigateToSettings() },
                )
            }
        },
        bottomBar = {
            if (currentTab != null) {
                LecteurBottomBar(
                    currentTab = currentTab,
                    onTabClick = { navController.navigateToTab(it) },
                )
            }
        },
    ) { innerPadding ->
        LecteurNavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LecteurTopBar(
    title: String,
    onPlayerClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    TopAppBar(
        title = { Text(title) },
        actions = {
            // Accès provisoire au lecteur, en attendant le mini-lecteur (GIRA-251).
            IconButton(onClick = onPlayerClick) {
                Icon(LecteurIcons.Play, contentDescription = stringResource(R.string.action_open_player))
            }
            IconButton(onClick = onSettingsClick) {
                Icon(LecteurIcons.Settings, contentDescription = stringResource(R.string.action_open_settings))
            }
        },
    )
}

@Composable
private fun LecteurBottomBar(
    currentTab: TopLevelDestination,
    onTabClick: (TopLevelDestination) -> Unit,
) {
    NavigationBar {
        TopLevelDestination.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == currentTab,
                onClick = { onTabClick(tab) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(stringResource(tab.labelRes)) },
            )
        }
    }
}

private fun NavDestination?.isOn(tab: TopLevelDestination): Boolean =
    this?.hierarchy?.any { it.hasRoute(tab.routeClass) } == true

/** Change d'onglet sans empiler : une seule pile par onglet, état sauvegardé puis restauré. */
private fun NavHostController.navigateToTab(tab: TopLevelDestination) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
