package fr.lecteurmp3.navigation

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import fr.lecteurmp3.R
import fr.lecteurmp3.core.ui.icon.LecteurIcons
import fr.lecteurmp3.feature.audiobooks.navigation.AudiobooksRoute
import fr.lecteurmp3.feature.library.navigation.LibraryRoute
import fr.lecteurmp3.feature.playlists.navigation.PlaylistsRoute
import fr.lecteurmp3.feature.search.navigation.SearchRoute
import kotlin.reflect.KClass

/** Les 4 onglets de la barre de navigation, dans l'ordre d'affichage (design-system.md). */
enum class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    val icon: ImageVector,
    @StringRes val labelRes: Int,
) {
    MUSIC(LibraryRoute, LibraryRoute::class, LecteurIcons.Music, R.string.tab_music),
    BOOKS(AudiobooksRoute, AudiobooksRoute::class, LecteurIcons.Book, R.string.tab_books),
    PLAYLISTS(PlaylistsRoute, PlaylistsRoute::class, LecteurIcons.Playlist, R.string.tab_playlists),
    SEARCH(SearchRoute, SearchRoute::class, LecteurIcons.Search, R.string.tab_search),
}
