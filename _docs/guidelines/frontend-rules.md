# Règles front-end — Index (conventions d'interface)

> Conventions de mise en œuvre **front** que tout écran/composant généré doit
> respecter. Vérifiées à l'Étape 4bis (`/clara-app-ai-dev-plugin:sdd-verify-full`) par
> l'agent `coherence-checker`.
>
> **Complément du design system :** le **socle visuel partagé** (tokens, composants
> canoniques, a11y de base) vit dans
> [`../architecture/design-system.md`](../architecture/design-system.md) ; **ici**
> vivent les **conventions d'assemblage**, découpées **par domaine** comme les
> autres guidelines (`frontend-rules/<domaine>.md`, un fichier par domaine déclaré
> dans [`../architecture/domains.md`](../architecture/domains.md)). Ce fichier est
> l'**index** : conventions transverses + liens vers les fichiers de domaine.
>
> À ne pas confondre avec `technical-rules/` (norme de code générale, plutôt back)
> ni avec `rules/<domaine>-rules.md` (règles spécifiques ajoutées à la main).

## Conventions transverses (tous domaines)

> **État lecteurMp3 (2026-12-07) :** navigation, bord à bord et thème appliqués par GIRA-21 (cf. « Navigation & insets »).
> Les points marqués « décidé » viennent du cadrage et des maquettes ; les autres restent
> à fixer.

### Plateforme (décidé)

- UI 100 % **Jetpack Compose** + Material 3, **thème sombre uniquement** (cf.
  `../architecture/design-system.md`).
- **Affichage bord à bord obligatoire** (Android 16) : gérer les `WindowInsets` sur chaque
  écran (GIRA-23).
- **Retour prédictif** supporté (Navigation Compose, GIRA-22).
- Chaque écran gère explicitement ses états **vide, chargement et permission manquante**
  (GIRA-67).

### Navigation & insets (GIRA-21)

- Chaque feature expose dans son paquet `navigation` : `XxxRoute` (`@Serializable`),
  `NavGraphBuilder.xxxScreen(...)` et `NavController.navigateToXxx()`. Le graphe est
  assemblé uniquement dans `:app` (`LecteurNavHost`) ; un écran ne reçoit jamais de
  `NavController`, seulement des lambdas (`onBack`, `onXxxClick`).
- Un écran d'onglet est affiché sous la barre du haut et la barre de navigation de
  `LecteurApp`. Un écran plein écran (Lecteur, Réglages) a son propre `Scaffold` avec
  `TopAppBar` et bouton retour.
- Insets : tout parent qui applique un `padding(innerPadding)` le **consomme**
  (`consumeWindowInsets(innerPadding)`). Le contenu ajoute ensuite `safeDrawingPadding()`,
  qui n'applique que les insets restants : jamais de double marge.

### Composants & design system

- Réutiliser **en priorité** les composants canoniques du design system ; ne créer
  un composant que s'il manque, et le consigner alors dans `design-system.md`.
- Aucune valeur visuelle en dur : passer par les tokens du thème Compose.

### Structure & nommage

- _Organisation des composants/pages, conventions de nommage (ex. `PascalCase.vue`)._

### État & données

- _Gestion d'état, récupération de données, respect des **contrats d'interface** de
  la spec (types/API)._

### Formulaires & validation

- _Validation côté client, affichage et **annonce** des erreurs._

### Internationalisation

- Interface **en français uniquement** ; libellés dans `strings.xml` (pas de texte en dur
  dans les composables).

### Accessibilité

- Zones tactiles d'au moins 48 dp ; `contentDescription` en français sur tout bouton icône
  et tout curseur (TalkBack, GIRA-275) ; contrastes 4,5:1 (GIRA-274).

## Conventions par domaine

_Un fichier par domaine ; détail dans `frontend-rules/<domaine>.md`._

| Domaine | Fichier |
|---------|---------|
| _aucun fichier de domaine à ce jour_ | |
