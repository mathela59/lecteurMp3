# Design system — Socle d'interface (le « comment on construit l'UI »)

> **État lecteurMp3 (2026-12-07) :** thème minimal codé (GIRA-24, `core/ui/.../theme/`) : schéma sombre unique avec les couleurs des maquettes ci-dessous et l'accent ambre fixe. Pas encore de typographie ni d'accent tiré de la pochette. Icônes provisoires : `LecteurIcons` (`core/ui/.../icon/`). Barre de navigation : `NavigationBar` Material 3 standard dans `app/.../ui/LecteurApp.kt`, en attendant le composant canonique. Le socle sera produit par GIRA-242 « Thème Compose et composants de base » (tickets GIRA-243 à GIRA-248). La section **« Cible issue des maquettes »** ci-dessous fixe la direction choisie ; les sections 1 à 4 (gabarit) seront remplies avec le code réel.

## Cible issue des maquettes (non encore implémentée)

Maquettes de référence : canvas « Maquettes lecteur MP3 » (https://claude.ai/artifact/LTt9V1dJUZtTDngWT34Bkr), 11 écrans + 1 composant, 390 × 844.

**Décisions de direction (2026-12-06) :** ambiance **sombre et immersive**, **thème sombre uniquement** (pas de thème clair), la pochette domine l'écran, couleur d'accent tirée de la pochette. Le design system d'organisation (Odyssey, conçu pour les applis web internes) n'est **pas** utilisé.

| Catégorie | Valeurs des maquettes |
|---|---|
| Fond | `#0E0E12` |
| Surfaces | `#16161D` (cartes), `#1F1F27` (mini-lecteur, champs), `#24242D` / `#2A2A33` (pistes de progression) |
| Bordures | `#34343F`, `#44444F` |
| Texte | principal `#F2F2F5`, secondaire `#A0A0AE`, atténué `#8A8A98` |
| Accent | ambre `#F4A259` par défaut ; extrait de la pochette (Palette) avec l'ambre en repli (GIRA-245) ; texte sur accent `#1A1206` |
| Fonds teintés | lecteur et pages de détail : dégradé de la couleur de la pochette vers le fond (GIRA-246 anime la transition) |
| Typographie | titres **Space Grotesk** (700), texte **Inter** (400 à 600) |
| Rayons | puces 18, boutons pilule 20 à 26, cartes et pochettes 12 à 24, widgets 28 |
| Zones tactiles | 48 dp minimum ; bouton lecture principal 80 dp |

**Composants canoniques prévus** (GIRA-247, GIRA-250, GIRA-251) : pochette, puce de filtre, bouton lecture, barre de progression, curseur, barre de navigation à 4 onglets (Musique, Livres, Playlists, Recherche) avec pastille sur l'onglet actif, mini-lecteur persistant. Icônes vectorielles au trait (GIRA-248), jamais d'emoji.

**Accessibilité visée** (GIRA-273) : contrastes 4,5:1, grandes tailles de police, descriptions TalkBack sur les boutons icônes et les curseurs.

> Référentiel **stable** du front-end : les briques visuelles et d'interaction
> réutilisées partout dans l'application — **design tokens**, **composants
> canoniques**, **layout/responsive** et **socle d'accessibilité**. C'est l'équivalent
> front de [`patterns.md`](patterns.md) (qui recense les bons patterns applicatifs,
> plutôt back).
>
> **À distinguer de :**
> - `../guidelines/frontend-rules/` = les **conventions front par domaine** (comment
>   assembler des écrans dans un domaine donné : structure de page, formulaires, états…).
> - `../guidelines/technical-rules/` = la **norme de code** générale (formatage, nommage…).
> - Ici = le **vocabulaire visuel partagé** : ce avec quoi on construit, pas comment
>   on l'agence feature par feature.

> **D'où vient ce document ?** Il n'est **pas** rempli par `/clara-app-ai-dev-plugin:sdd-init`
> (qui ne pose que ce gabarit vide). Son **socle initial** est produit par un
> **ticket fondateur** « Socle design system » — un *enabler* traité par le cycle
> SDD normal (`/clara-app-ai-dev-plugin:sdd-spec` → `:sdd-implement`), car les tokens,
> le thème et les composants de base **sont du code** et doivent être tracés à un
> ticket JIRA (règle d'or). Ensuite il **grandit par accrétion** : chaque feature qui
> crée un composant ou un token réutilisable l'inscrit ici (comme une `[BR-…]` se
> consigne au fil de l'eau). Un design system n'est jamais « figé d'avance ».

## 1. Design tokens

> Valeurs primitives nommées, source unique de la cohérence visuelle. Aucune valeur
> « en dur » dans les composants : tout passe par un token.

| Catégorie | Tokens | Référence (thème / config) |
|-----------|--------|----------------------------|
| _Couleurs_ | _ex: `color-primary`, `color-danger`, `color-surface`_ | `…` |
| _Typographie_ | _ex: `font-body`, `text-h1`, `leading-normal`_ | `…` |
| _Espacement_ | _ex: `space-2`, `space-4`, `space-8`_ | `…` |
| _Rayons / ombres_ | _ex: `radius-md`, `shadow-card`_ | `…` |
| _Breakpoints_ | _ex: `sm`, `md`, `lg`, `xl`_ | `…` |

## 2. Composants canoniques

> Les briques d'UI réutilisables (l'inventaire du design system). Tout écran se
> compose **en priorité** de ces composants ; on n'en crée un nouveau que s'il
> manque, et on le consigne alors ici.

### Format d'une entrée

```markdown
### <Nom du composant> (ex: Button)

**Intention :** à quoi il sert, quand l'employer.
**Variantes / props :** primary | secondary | danger ; tailles ; états (loading, disabled).
**Tokens utilisés :** color-primary, space-4…
**Accessibilité :** rôle ARIA, focus visible, libellé attendu.
**Référence code :** `src/.../Button.vue` (composant de référence).
```

| Composant | Intention | Variantes | Référence code |
|-----------|-----------|-----------|----------------|
| _ex: Button_ | _Action primaire/secondaire_ | _primary, secondary, danger_ | `…` |
| _ex: Input_ | _Saisie texte + état d'erreur_ | _text, password, error_ | `…` |
| _ex: Modal_ | _Dialogue bloquant_ | _—_ | `…` |

## 3. Layout & responsive

- _Grille / conteneurs, gouttières._
- _Stratégie responsive (mobile-first ?), usage des breakpoints._
- _Zones d'app (header, sidebar, contenu), navigation._

## 4. Socle d'accessibilité (a11y)

> Exigence **minimale transverse**, opposable en vérification (`/clara-app-ai-dev-plugin:sdd-verify-full`).

- **Niveau cible** : _ex. WCAG 2.1 AA._
- **Invariants** : focus visible, navigation clavier complète, contrastes conformes,
  libellés/`aria-*` sur les éléments interactifs, ordre de tabulation cohérent.
- _Toute exigence d'accessibilité **propre à un domaine** (ex. annonce d'erreur de
  formulaire) est précisée dans `../guidelines/frontend-rules/<domaine>.md` ; si elle
  est contractuelle/métier, c'est aussi une `[BR-…]`._
