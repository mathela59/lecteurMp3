package fr.lecteurmp3

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** Racine du graphe Hilt : déclarée dans le manifeste (`android:name`). */
@HiltAndroidApp
class LecteurApplication : Application()
