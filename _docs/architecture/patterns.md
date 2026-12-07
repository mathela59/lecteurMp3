# Patterns applicatifs — Solutions récurrentes employées

> Recense les **patterns d'architecture et de conception** réellement utilisés dans
> l'application (le « comment on fait, partout pareil ») : structure en couches,
> accès aux données, validation, autorisation, gestion d'erreurs, etc.
>
> **À distinguer de :**
> - `../guidelines/technical-rules/` = la **norme de code** (formatage, nommage…).
> - `../guidelines/common-pitfalls/` = les **anti-patterns** `[PIT-…]` (ce qu'il ne
>   faut **pas** faire).
> - Ici = les **bons patterns adoptés**, pour que tout nouveau code s'y conforme et
>   que l'onboarding soit immédiat.
>
> Alimenté au fil du cycle SDD ; en reprise legacy, `/clara-app-ai-dev-plugin:sdd-legacy`
> documente les patterns repérés dans le code existant.

## Format d'une entrée

```markdown
### <Nom du pattern> (ex: Repository)

**Intention :** quel problème il résout.
**Où :** couches / modules où il s'applique (ex: accès données back).
**Mise en œuvre :** convention concrète attendue (classes, dossiers, signatures).
**Exemple :** `src/...` (fichier de référence dans le code).
```

## Patterns recensés

| Pattern | Intention | Où | Référence code |
|---------|-----------|----|----------------|
| Plugins de convention Gradle | Un seul endroit pour SDK, Java 21 et Compose ; chaque module n'applique qu'un plugin `lecteur.android.*` | build | `build-logic/convention/src/main/kotlin/` |
| Catalogue de versions unique | Toutes les versions et coordonnées dans un fichier ; aucune version en dur dans un `build.gradle.kts` | build | `gradle/libs.versions.toml` |
| Modularisation core / feature | `core/*` = couches partagées (données, lecture, UI) ; `feature/*` = un module par écran fonctionnel, dépend de `core/*`, jamais d'un autre `feature/*` ; seul `:app` assemble les features (choix de conception GIRA-15) | tous | `settings.gradle.kts`, `AndroidFeatureConventionPlugin.kt` |
| Injection par Hilt | Graphe de dépendances généré (KSP) ; injection par constructeur, `@Binds` pour interface → implémentation ; un module ne choisit jamais lui-même ses implémentations (GIRA-18) | tous | `build-logic/convention/src/main/kotlin/AndroidHiltConventionPlugin.kt`, `app/src/main/kotlin/fr/lecteurmp3/LecteurApplication.kt` |
| Dispatchers injectés | Changer de thread sans `Dispatchers.*` en dur, pour pouvoir substituer un dispatcher de test ; qualifier `@Dispatcher(LecteurDispatcher.IO / Default)` et `@ApplicationScope` (GIRA-20) | data, lecture | `core/common/src/main/kotlin/fr/lecteurmp3/core/common/` |
| MVVM à flux unidirectionnel | `ViewModel` Hilt exposant un unique `StateFlow<UiState>` dérivé des `Flow` des dépôts ; actions = fonctions publiques ; écran route (ViewModel) / écran sans état (GIRA-19) | ui (`feature/*`) | conventions : `../guidelines/technical-rules.md` § Architecture ; premier écran avec ViewModel : à venir (les écrans GIRA-25 sont sans état) |
| Navigation par feature | Chaque `feature/*` expose sa route type-safe et son extension `NavGraphBuilder` ; `:app` assemble le graphe, ce qui garde les features indépendantes entre elles (GIRA-22) | ui | `app/src/main/kotlin/fr/lecteurmp3/navigation/LecteurNavHost.kt`, `feature/*/…/navigation/` |
| Écriture sûre de fichier | Écrire dans une copie temporaire voisine puis remplacer par `Files.move` atomique ; jamais d'écriture en place | données / tags | validé en spike : `spikes/id3-tags/src/main/kotlin/spike/Main.kt`, RAPPORT GIRA-217 |
