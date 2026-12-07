# Architecture système — Vision technique globale

## Vue d'ensemble

Application Android **personnelle** (installation directe, pas de Play Store) qui lit les
MP3 **stockés sur le téléphone** : musique et livres audio. Pas de streaming, pas de
backend, pas de compte utilisateur, pas d'iOS (même à terme).

**Appareil cible :** le téléphone de l'utilisateur, un Pixel sous Android 16 (build
`BP2A.250605.031.A2`, API 36). Pour le développement : AVD `spike36`
(`system-images;android-36;google_apis;x86_64`, lancé avec `-gpu guest`).

**Conséquences de l'absence de Play Store** (décisions du 2026-12-06) :
- permission « accès à tous les fichiers » (`MANAGE_EXTERNAL_STORAGE`) acceptée : lecture et
  écriture directes des MP3, sans `createWriteRequest` ;
- installation par `adb` ; signature release avec un keystore local (GIRA-35) ;
- Android Auto masque les applis hors Play Store : il faut activer « Sources inconnues »
  dans les paramètres développeur d'Android Auto (GIRA-185) ;
- `minSdk` = version du téléphone (36) : pas de code de compatibilité.

**État au 2026-12-07 :** squelette navigable. Socle d'architecture posé (GIRA-17 : Hilt, dispatchers
injectés dans `:core:common`, conventions MVVM). Navigation et écrans vides en place (GIRA-21 :
Navigation Compose type-safe, bord à bord, thème sombre minimal, 6 écrans squelettes dans
`feature/*`). `:core:data` et `:core:player` sont encore vides. Seul savoir technique validé : le
spike ID3 (`spikes/id3-tags/RAPPORT.md`, GIRA-217).

Flux cible :

```
Fichiers MP3 (/sdcard) ──MediaStore──▶ core/data (Room + FTS, DataStore, tags jaudiotagger)
                                             │
                     core/player (Media3 : ExoPlayer + MediaLibraryService)
                                             │
             feature/* (écrans Compose) ◀────┴────▶ notification, Android Auto, widget
```

Dépendances externes : aucune en réseau. Système : MediaStore, `MediaScannerConnection`,
stockage partagé (accès à tous les fichiers acceptable, usage personnel).

## Stack technique

| Domaine | Choix | Source |
|---|---|---|
| Langage, UI | Kotlin 2.4.21, Jetpack Compose (BOM 2026.12.00), Material 3 | `gradle/libs.versions.toml` |
| Lecture | Media3 (ExoPlayer + `MediaLibraryService`) | prévu (`README.md`) |
| Données | MediaStore → Room (FTS), DataStore | prévu |
| Tags ID3 | jaudiotagger 3.0.1 | validé, GIRA-217 |
| Build | AGP 9.5.3, plugins de convention `build-logic/`, catalogue de versions | `build-logic/convention/` |
| Injection | Hilt 2.61 (KSP 2.3.15), `androidx.hilt` 1.4.0 ; coroutines 1.11.0 | GIRA-18, GIRA-20 |
| Navigation | Navigation Compose 2.10.2 (routes type-safe `@Serializable`, kotlinx-serialization 1.13.0), retour prédictif | GIRA-22 |
| Cible | minSdk 36, targetSdk 36, compileSdk 37.2, Java/Kotlin 21 | `libs.versions.toml`, `ProjectExtensions.kt` |

> **compileSdk 37.2** : imposé par Compose BOM 2026.12.00 (`androidx.compose.ui` 1.13 exige
> de compiler avec l'API 37.1 ou plus). Réglé via `compileSdkMinor` dans le catalogue ;
> sans effet sur `minSdk`/`targetSdk`.

Prévus par le backlog, pas encore déclarés dans le build :

| Brique | Usage | Ticket |
|---|---|---|
| Room (+ FTS4) | bibliothèque, playlists, livres, index de recherche | GIRA-42, GIRA-150 |
| DataStore | préférences, réglages d'égaliseur | GIRA-174 |
| WorkManager | rescan périodique | GIRA-51 |
| Media3 ExoPlayer + `MediaLibraryService` | lecture, notification, Android Auto | GIRA-69 |
| Coil | pochettes (fetcher personnalisé) | GIRA-62 |
| `android.media.audiofx` (`Equalizer`, `BassBoost`, `LoudnessEnhancer`) | égaliseur | GIRA-168 |
| Jetpack Glance | widget | GIRA-201 |
| ktlint, detekt, JUnit 5, MockK, Turbine, tests UI Compose | qualité et tests | GIRA-31 à GIRA-33 |

**Modules** (`settings.gradle.kts`) : `:app` (assemblage), `:core:common` (dispatchers,
scopes), `:core:data`, `:core:player`,
`:core:ui`, `:feature:{library,audiobooks,player,playlists,search,settings}`.
`spikes/` = prototypes jetables, hors build principal.

## Conventions de branche

> Référence utilisée par `/clara-app-ai-dev-plugin:sdd-spec` pour proposer un nom de branche.

Tickets gira locaux, clé `GIRA-<n>`. Dépôt git local sur la branche `master`, **aucun
commit à ce jour** (2026-12-06).

- Feature : `feat/<TICKET>-<slug>` (ex: `feat/GIRA-39-index-mediastore`)
- Correctif : `fix/<TICKET>-<slug>`
- Legacy/doc : `docs/<TICKET>-<slug>`

## Détails d'implémentation par zone

### Build (`build-logic/`)

- `lecteur.android.application` / `lecteur.android.library` : SDK et Java 21 communs
  (`ProjectExtensions.kt:configureAndroidCommon`).
- `lecteur.android.compose` : active Compose et ajoute BOM, ui, material3, tooling.
- `lecteur.android.hilt` : KSP + plugin Hilt + `hilt-android` / `hilt-android-compiler`.
- `lecteur.android.feature` = library + compose + hilt + `:core:ui` + lifecycle-compose +
  `hilt-lifecycle-viewmodel-compose` + plugin de sérialisation Kotlin, `navigation-compose`,
  `kotlinx-serialization-core` (routes type-safe, GIRA-22).
- Release de `:app` : R8 minify + shrink resources (`app/build.gradle.kts`). APK release
  encore non signé (keystore : GIRA-35).

### Point d'entrée (`app/`)

- `LecteurApplication` (`@HiltAndroidApp`, déclarée dans le manifeste) : racine du graphe Hilt.
- `MainActivity` (`@AndroidEntryPoint`) : `enableEdgeToEdge` avec `SystemBarStyle.dark`
  (barres système transparentes, icônes claires même si le système est en thème clair),
  puis `LecteurTheme { LecteurApp() }`.
- `ui/LecteurApp.kt` : coquille `Scaffold` — barre du haut (titre de l'onglet, accès
  Lecteur et Réglages) et `NavigationBar` à 4 onglets, affichées seulement sur les onglets.
  `contentWindowInsets = 0` : les barres gèrent les barres système, chaque écran les insets
  restants.
- `navigation/LecteurNavHost.kt` : graphe unique, départ sur Musique. Chaque feature
  expose `XxxRoute` (`@Serializable data object`), `NavGraphBuilder.xxxScreen()` et
  `NavController.navigateToXxx()` dans son paquet `navigation` ; seul `:app` les assemble.
  `navigation/TopLevelDestination.kt` : les 4 onglets (Musique → `:feature:library`,
  Livres → `:feature:audiobooks`, Playlists, Recherche). Lecteur et Réglages sont des
  destinations plein écran avec retour.
- Changement d'onglet : `popUpTo(start) { saveState }`, `launchSingleTop`, `restoreState`
  (une pile par onglet). Retour prédictif : `android:enableOnBackInvokedCallback="true"`
  dans le manifeste, animations gérées par Navigation Compose.

### UI partagée (`core/ui`)

- `theme/` : `LecteurTheme`, schéma sombre unique d'après les maquettes, accent ambre ;
  ni thème clair ni couleurs dynamiques Material You (GIRA-24).
- `icon/LecteurIcons` : icônes provisoires (tracés Material) en un seul point d'entrée,
  à remplacer par les icônes au trait de GIRA-248.
- `component/EmptyScreenContent` : contenu d'un écran encore vide (titre et message).

### Tags ID3

Voir [`../guidelines/technical-rules/tag.md`](../guidelines/technical-rules/tag.md)
(réglages jaudiotagger, écriture sûre) et les pièges
[`../guidelines/common-pitfalls/tag.md`](../guidelines/common-pitfalls/tag.md).
