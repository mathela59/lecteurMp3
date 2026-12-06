# Lecteur MP3

Application Android personnelle pour écouter les MP3 stockés sur le téléphone : musique et livres audio. Elle n'est pas destinée au Play Store et s'installe directement sur le téléphone.

Fonctionnalités prévues : bibliothèque et indexation, lecture en arrière-plan, livres audio (reprise, chapitres, vitesse, minuteur), playlists, recherche, égaliseur, Android Auto, widget, édition des tags ID3.

## Stack

| Domaine | Choix |
|---|---|
| Langage, interface | Kotlin, Jetpack Compose, Material 3 |
| Lecture | Media3 (ExoPlayer + `MediaLibraryService`) |
| Injection | Hilt (KSP), dispatchers injectés |
| Données | MediaStore vers Room (FTS pour la recherche), DataStore |
| Tags ID3 | jaudiotagger 3.0.1, validé par le spike GIRA-217 (voir `spikes/id3-tags/RAPPORT.md`) |
| Cible | minSdk 36 (Android 16), targetSdk 36, compileSdk 37.2, Java/Kotlin 21 |

## Structure

```
app/                 point d'entrée, assemble les modules
core/common          dispatchers et scopes injectés (Hilt)
core/data            MediaStore, Room, DataStore, tags
core/player          service Media3 et contrôleur de lecture
core/ui              thème et composants Compose partagés
feature/library      bibliothèque musicale
feature/audiobooks   livres audio
feature/player       écrans de lecture
feature/playlists    playlists
feature/search       recherche
feature/settings     réglages
build-logic/         plugins Gradle de convention (lecteur.android.*)
spikes/              prototypes jetables (validation technique)
```

Toutes les versions sont dans `gradle/libs.versions.toml`. Les réglages communs (SDK, Java 21, Compose) sont appliqués par les plugins de `build-logic/` :

| Plugin | Usage |
|---|---|
| `lecteur.android.application` | module `:app` |
| `lecteur.android.library` | modules `:core:*` |
| `lecteur.android.compose` | ajoute Compose à un module |
| `lecteur.android.hilt` | ajoute Hilt (KSP) à un module |
| `lecteur.android.feature` | modules `:feature:*` : bibliothèque, Compose, Hilt et `:core:ui` |

## Prérequis

- JDK 21
- SDK Android avec `platforms;android-37.2` ; le fichier `local.properties` contient `sdk.dir=…`
- Émulateur facultatif : AVD Android 16 (`system-images;android-36;google_apis;x86_64`)

## Commandes

```bash
./gradlew :app:assembleDebug        # APK de développement
./gradlew :app:assembleRelease      # APK minifié (signature : GIRA-35)
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Suivi

Les tickets sont gérés avec `gira` (commande `gira tree`).
