package fr.lecteurmp3.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

/**
 * Schéma de couleurs unique de l'appli : sombre, d'après les maquettes, accent ambre.
 * Pas de thème clair ni de couleurs dynamiques Material You (décision design-system.md).
 * Thème minimal (GIRA-24) : GIRA-243 à GIRA-245 l'affineront (typographie, accent tiré de la pochette).
 */
internal val LecteurDarkColorScheme: ColorScheme = darkColorScheme(
    primary = AccentAmber,
    onPrimary = OnAccent,
    secondary = AccentAmber,
    onSecondary = OnAccent,
    background = Background,
    onBackground = TextPrimary,
    surface = Background,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceRaised,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = Background,
    surfaceContainerLow = SurfaceCard,
    surfaceContainer = SurfaceCard,
    surfaceContainerHigh = SurfaceRaised,
    surfaceContainerHighest = SurfaceTrackLow,
    secondaryContainer = SurfaceTrackHigh,
    onSecondaryContainer = TextPrimary,
    outline = BorderStrong,
    outlineVariant = Border,
)

@Composable
fun LecteurTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LecteurDarkColorScheme, content = content)
}
