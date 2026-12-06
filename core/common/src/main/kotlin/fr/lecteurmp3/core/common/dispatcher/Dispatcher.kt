package fr.lecteurmp3.core.common.dispatcher

import javax.inject.Qualifier

/**
 * Qualifie le [kotlinx.coroutines.CoroutineDispatcher] injecté.
 *
 * Aucun code ne référence `Dispatchers.IO` / `Dispatchers.Default` en dur : il reçoit
 * `@Dispatcher(LecteurDispatcher.IO) ioDispatcher: CoroutineDispatcher` par constructeur,
 * ce qui permet de le remplacer par un dispatcher de test.
 */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class Dispatcher(val dispatcher: LecteurDispatcher)

enum class LecteurDispatcher {
    /** E/S : fichiers, MediaStore, Room, DataStore, tags. */
    IO,

    /** Calcul CPU : tri, analyse, décodage. */
    Default,
}
