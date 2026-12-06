package fr.lecteurmp3.core.common.dispatcher

import javax.inject.Qualifier

/**
 * Qualifie le [kotlinx.coroutines.CoroutineScope] lié à la vie du processus, pour un travail
 * qui doit survivre à un écran (indexation, sauvegarde de position). `SupervisorJob` : l'échec
 * d'une tâche n'annule pas les autres.
 */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class ApplicationScope
