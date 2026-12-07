package fr.lecteurmp3

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import fr.lecteurmp3.core.ui.theme.LecteurTheme
import fr.lecteurmp3.ui.LecteurApp

/**
 * Point d'entrée unique. Affichage bord à bord (GIRA-23) avec barres système transparentes
 * et icônes claires quel que soit le thème du système : l'appli est toujours sombre (GIRA-24).
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent {
            LecteurTheme {
                LecteurApp()
            }
        }
    }
}
