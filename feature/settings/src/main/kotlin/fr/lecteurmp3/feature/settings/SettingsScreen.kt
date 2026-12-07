package fr.lecteurmp3.feature.settings

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import fr.lecteurmp3.core.ui.R as CoreUiR
import fr.lecteurmp3.core.ui.component.EmptyScreenContent
import fr.lecteurmp3.core.ui.icon.LecteurIcons
import fr.lecteurmp3.core.ui.theme.LecteurTheme

/**
 * Écran squelette « Réglages » (GIRA-25), plein écran avec retour.
 * Sans état, donc sans ViewModel pour l'instant.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(LecteurIcons.ArrowBack, contentDescription = stringResource(CoreUiR.string.core_ui_back))
                    }
                },
            )
        },
    ) { innerPadding ->
        EmptyScreenContent(
            title = stringResource(R.string.settings_empty_title),
            message = stringResource(R.string.settings_empty_message),
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0E0E12)
@Composable
private fun SettingsScreenPreview() {
    LecteurTheme { SettingsScreen(onBack = {}) }
}
