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

- MVVM, couches data / domain / ui, coroutines et `Flow` ; conventions détaillées à fixer
  par GIRA-19. Injection par Hilt (GIRA-18), dispatchers injectés (GIRA-20).

### Structure & nommage

- Package racine `fr.lecteurmp3` ; namespace d'un module = `fr.lecteurmp3.<couche>.<nom>`
  (ex. `fr.lecteurmp3.core.data`).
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
