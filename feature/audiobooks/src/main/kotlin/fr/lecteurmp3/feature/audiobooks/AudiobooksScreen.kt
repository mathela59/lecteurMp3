package fr.lecteurmp3.feature.audiobooks

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import fr.lecteurmp3.core.ui.component.EmptyScreenContent
import fr.lecteurmp3.core.ui.theme.LecteurTheme

/** Écran squelette de l'onglet « Livres » (GIRA-25) : sans état, donc sans ViewModel pour l'instant. */
@Composable
fun AudiobooksScreen(modifier: Modifier = Modifier) {
    EmptyScreenContent(
        title = stringResource(R.string.audiobooks_empty_title),
        message = stringResource(R.string.audiobooks_empty_message),
        modifier = modifier,
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0E0E12)
@Composable
private fun AudiobooksScreenPreview() {
    LecteurTheme { AudiobooksScreen() }
}
