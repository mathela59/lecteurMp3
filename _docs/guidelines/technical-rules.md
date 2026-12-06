# Règles techniques — Index (conventions de code)

> Conventions techniques que tout code généré doit respecter. Vérifiées à
> l'Étape 4bis (`/clara-app-ai-dev-plugin:sdd-verify-full`) par l'agent `coherence-checker`.
>
> **Découpage par domaine (d'emblée) :** le détail des conventions vit dans
> `technical-rules/<domaine>.md`, **un fichier par domaine** déclaré dans
> [`../architecture/domains.md`](../architecture/domains.md) — même s'il y a peu
> de domaines. Ce fichier est l'**index** : conventions transverses + liens vers
> les fichiers de domaine.
>
> À ne pas confondre avec `rules/<domaine>-rules.md` (règles spécifiques ajoutées
> à la main par le responsable du projet — cf. [`rules/README.md`](rules/README.md)).

## Conventions transverses (tous domaines)

### Langage & style

- Kotlin 2.4.21, cible JVM 21 (`ProjectExtensions.kt`). Build scripts en Kotlin DSL.
- **Aucun formateur ni linter configuré** à ce jour. Prévu : ktlint et detekt (GIRA-31).

### Architecture

Conventions fixées par GIRA-17 (GIRA-18 Hilt, GIRA-19 MVVM, GIRA-20 dispatchers).

**Couches et sens des dépendances** — `ui → domain → data`, jamais l'inverse :

| Couche | Où | Contenu | Interdit |
|---|---|---|---|
| ui | `feature/*` | écran `@Composable`, `ViewModel`, `UiState` | accès direct à Room, MediaStore, DataStore, fichiers |
| domain | `core/data` (paquet `domain`), facultative | cas d'usage `XxxUseCase` (une `operator fun invoke`) quand une logique combine plusieurs dépôts ou est partagée par plusieurs écrans | dépendance Android (sauf types du modèle) |
| data | `core/data`, `core/player` | interface `XxxRepository` + implémentation `DefaultXxxRepository`, sources (DAO Room, MediaStore, DataStore, jaudiotagger) | exposer une entité Room ou un `Cursor` hors du module |

- Un `ViewModel` dépend d'interfaces de dépôt ou de cas d'usage, jamais d'une implémentation.
- Pas de cas d'usage « passe-plat » qui ne fait qu'appeler un dépôt : le `ViewModel` appelle
  alors le dépôt directement.
- Un `feature/*` ne dépend jamais d'un autre `feature/*` (cf. `../architecture/patterns.md`).

**ViewModel et état d'écran (flux unidirectionnel)**

- Un écran = un `@HiltViewModel class XxxViewModel @Inject constructor(...) : ViewModel()`.
- L'état est **un seul** `val uiState: StateFlow<XxxUiState>` ; `XxxUiState` est une
  `sealed interface` (`Loading`, `Success(...)`, `Error`) ou une `data class` immuable.
  Il est dérivé des `Flow` des dépôts par
  `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), XxxUiState.Loading)`.
- Les actions de l'utilisateur sont des **fonctions publiques** du ViewModel (`onPlayClick(id)`) ;
  pas de `MutableStateFlow` exposé, pas de `LiveData`.
- Événements ponctuels (snackbar, navigation) : modélisés **dans l'état** puis acquittés
  (`onMessageShown()`), pas de `Channel`/`SharedFlow` d'événements.
- Côté Compose : l'écran « route » récupère le ViewModel par `hiltViewModel()` et collecte
  par `collectAsStateWithLifecycle()` ; il passe état et lambdas à un composable **sans
  ViewModel** (prévisualisable et testable).

**Coroutines et `Flow`**

- Lecture continue : le dépôt expose un `Flow<T>` (Room, DataStore) ; opération ponctuelle :
  `suspend fun`. Pas de callback ni de `LiveData` dans `data`.
- Une fonction `suspend` est **main-safe** : c'est la couche data qui change de thread par
  `withContext(ioDispatcher)` ou `flowOn(ioDispatcher)`, pas l'appelant.
- **Dispatchers injectés** : jamais `Dispatchers.IO` / `Dispatchers.Default` en dur. Les
  recevoir par constructeur avec `@Dispatcher(LecteurDispatcher.IO)` (`:core:common`).
  `Dispatchers.Main` n'est pas injecté : `viewModelScope` l'utilise déjà.
- Travail qui doit survivre à un écran : `@ApplicationScope CoroutineScope` injecté
  (`SupervisorJob` + `Default`), jamais `GlobalScope`.

**Injection (Hilt)**

- Hilt, génération par **KSP** (pas de kapt). Un module qui déclare des classes injectées
  applique le plugin `lecteur.android.hilt` (déjà inclus par `lecteur.android.feature`).
- Injection **par constructeur** (`@Inject constructor`) par défaut ; `@Provides` seulement
  pour un type tiers ou une construction par fabrique (Room, DataStore, `ExoPlayer`).
- Liaison interface → implémentation : `@Binds` dans un `abstract class` `@Module`.
- Modules Hilt dans le paquet `di` du module Gradle, `internal`, nommés `XxxModule`,
  installés dans `SingletonComponent` sauf besoin contraire ; `@Singleton` uniquement pour
  ce qui porte un état partagé ou coûte cher (base Room, lecteur).
- Points d'entrée : `LecteurApplication` (`@HiltAndroidApp`), `MainActivity`
  (`@AndroidEntryPoint`) ; le futur `MediaLibraryService` (GIRA-69) sera aussi `@AndroidEntryPoint`.

### Structure & nommage

- Package racine `fr.lecteurmp3` ; namespace d'un module = `fr.lecteurmp3.<couche>.<nom>`
  (ex. `fr.lecteurmp3.core.data`).
- `:core:common` : code transverse sans dépendance métier (dispatchers, scopes) ; tout
  module `core/*` peut en dépendre, il ne dépend d'aucun autre module du projet.
- Chaque module applique **un plugin de convention** `lecteur.android.*` et ne redéclare
  ni SDK ni options Java (cf. `../architecture/patterns.md`).
- Toute dépendance passe par `gradle/libs.versions.toml` (alias `libs.*`).
- `spikes/` : prototypes jetables, hors `settings.gradle.kts` ; jamais importés par l'appli.

### Tests

- Aucun test ni dépendance de test dans le build actuel. Prévu : JUnit 5, MockK, Turbine
  pour les tests unitaires (GIRA-32) et tests UI Compose (GIRA-33).
- Les comportements dépendant d'Android (MediaStore, R8, ART) se valident sur l'émulateur
  Android 16 ou le téléphone, en **build release minifié** quand une bibliothèque utilise
  la réflexion (cf. [PIT-TAG-MINIFY-STRIPS-REFLECT]).

### Erreurs & logs

- Non défini. Les bibliothèques bavardes sur `java.util.logging` (jaudiotagger) sont réduites au silence (cf. `technical-rules/tag.md`).

### Sécurité

- `local.properties`, keystores (`*.jks`, `*.keystore`, `keystore.properties`) jamais committés (`.gitignore`).
- `android:allowBackup="false"` (`app/src/main/AndroidManifest.xml`).
- Release minifiée par R8 : toute bibliothèque à réflexion apporte ses règles `-keep`
  dans `app/proguard-rules.pro`.

## Conventions par domaine

_Un fichier par domaine ; détail dans `technical-rules/<domaine>.md`._

| Domaine | Fichier |
|---------|---------|
| Tags ID3 | [`technical-rules/tag.md`](technical-rules/tag.md) |
