# `_docs/` — Documentation du projet (source de vérité SDD)

> **Principe directeur : « Si ce n'est pas dans la spec, ce n'est pas codé. »**

`_docs/` est la **source de vérité unique** du projet : besoin métier, conception
technique, règles et traçabilité y vivent **avec le code**, versionnées dans le
même dépôt. La méthodologie **SDD** (Spec-Driven Development) maintient ce dossier
au rythme du développement.

> Le tiret bas de `_docs` est volontaire : il fait remonter le dossier **en haut**
> de l'arborescence de l'IDE. Cette structure est déployée par
> `/clara-app-ai-dev-plugin:sdd-init` et ne doit pas être renommée.

## Arborescence

```text
_docs/
├── README.md                    # ce fichier
├── glossary.md                  # GLOSSAIRE métier (langage ubiquitaire)
├── architecture/                # le « comment » global, stable
│   ├── system-architecture.md   #   vision technique + conventions de branche
│   ├── data-model.md            #   règles BdD + STRATÉGIE DE SUPPRESSION par entité
│   ├── patterns.md              #   patterns applicatifs employés (bons patterns)
│   ├── design-system.md         #   SOCLE UI : design tokens, composants canoniques, a11y
│   ├── api-design.md            #   SOCLE D'API : versioning, réponse/erreur, pagination, statuts
│   ├── domains.md               #   LISTE CANONIQUE des domaines + préfixes [BR-…]
│   ├── legacy-[zone].md         #   specs rétroactives (cartographie du legacy, via git+JIRA)
│   └── reverse-[zone].md        #   cartographie rétro-ingénierie (analyse statique, sans git/JIRA)
├── guidelines/                  # les règles, découpées PAR DOMAINE d'emblée
│   ├── technical-rules.md       #   index des conventions techniques
│   ├── technical-rules/<dom>.md #   conventions techniques générales du domaine
│   ├── frontend-rules.md        #   index des conventions front (assemblage d'écrans)
│   ├── frontend-rules/<dom>.md  #   conventions front du domaine (domaines à incidence UI)
│   ├── business-rules.md        #   index des DOMAINES (description + compteurs + lien)
│   ├── business-rules/<dom>.md  #   détail + REGISTRE CANONIQUE des [BR-<DOM>-<SLUG>] du domaine
│   ├── common-pitfalls.md       #   index des DOMAINES des anti-patterns [PIT-…] (REX)
│   ├── common-pitfalls/<dom>.md #   détail + registre des [PIT-<DOM>-<SLUG>] du domaine
│   ├── authorization.md         #   DROITS & RÔLES (matrice rôles × fonctionnalités)
│   ├── traceability-matrix.md   #   index de COUVERTURE par domaine (tracées/manquantes)
│   ├── traceability-matrix/<dom>.md #   détail Règle ↔ Code du domaine
│   └── rules/<dom>-rules.md     #   règles spécifiques ajoutées À LA MAIN
└── specs/                       # le « quoi » par feature, dans le temps
    ├── feat-[ticket]-ticket.md  #   spec de la feature en cours (WIP → validé)
    └── archives/                #   specs des features terminées
```

## Les trois niveaux

### 1. `architecture/` — le socle stable
La vision technique d'ensemble et les invariants. **`domains.md` est central** :
c'est la **liste canonique des domaines** fonctionnels et de leurs préfixes
`[BR-…]` (AUTH, PAY, USER…). On le met à jour **avant** d'introduire un nouveau
domaine. **`data-model.md`** porte aussi la **stratégie de suppression** par entité
(soft/hard, cascade, rétention). **`patterns.md`** recense les **bons patterns
applicatifs** employés (distinct des anti-patterns `[PIT-…]`). **`design-system.md`**
porte le **socle d'interface** (design tokens, composants canoniques, a11y) —
équivalent front de `patterns.md` ; son socle initial naît d'un **ticket fondateur**
« Socle design system », puis grandit par accrétion. **`api-design.md`** porte le
**socle de contrat d'API** (versioning, format de réponse/erreur, pagination, statuts,
auth) — le contrat de couplage front↔back ; la surface OpenAPI reste **générée depuis
le code**, jamais recopiée ici. Les `legacy-[zone].md`
sont produits par `/clara-app-ai-dev-plugin:sdd-legacy` (cartographie rétroactive
via git + JIRA) ; les `reverse-[zone].md` par
`/clara-app-ai-dev-plugin:sdd-reverse-eng` (rétro-ingénierie par analyse statique,
pour un code **sans git ni JIRA** — **baseline inférée à valider**).

> **`glossary.md` (racine de `_docs/`)** : le **langage ubiquitaire** du projet —
> chaque terme métier défini une fois, employé partout (specs, `[BR-…]`, code).

### 2. `guidelines/` — les règles, par domaine
Pattern **index + feuilles par domaine**, mis en place dès le départ (pas d'attente
que les fichiers grossissent) :

- **`business-rules.md`** : **index des domaines** (nom, code, description courte,
  compteurs `Règles`/`Actives`/`Inactives`, lien). Le **détail et le registre
  canonique** des `[BR-…]` vivent dans
  [`business-rules/<domaine>.md`](business-rules/README.md), où se vérifie l'unicité
  des identifiants **par domaine**.
- **`technical-rules.md`** : index des conventions techniques ; détail par domaine
  dans [`technical-rules/<domaine>.md`](technical-rules/README.md).
- **`frontend-rules.md`** : index des **conventions front** (assemblage d'écrans :
  composants, formulaires, états, a11y) ; détail par domaine dans
  [`frontend-rules/<domaine>.md`](frontend-rules/README.md). Complète le socle visuel
  partagé de [`../architecture/design-system.md`](architecture/design-system.md).
- **`common-pitfalls.md`** : **index des domaines** des **anti-patterns `[PIT-…]`**
  (retour d'expérience né d'un bug réel) ; détail **et registre canonique** par
  domaine dans [`common-pitfalls/<domaine>.md`](common-pitfalls/README.md). Complète
  `technical-rules` (norme *a priori*) par le **REX *a posteriori***.
- **`authorization.md`** : **droits & rôles** — matrice rôles × fonctionnalités
  (qui peut faire quoi). Chaque spec documente en plus ses droits ; les accès non
  triviaux sont aussi des `[BR-…]`.
- **`traceability-matrix.md`** : **index de couverture** par domaine (règles
  existantes / tracées / manquantes + lien) ; le **détail Règle ↔ Code** (fichiers
  back/front + ticket) vit dans
  [`traceability-matrix/<domaine>.md`](traceability-matrix/README.md), tenu à jour à
  chaque ajout/modification de règle.
- **`rules/<domaine>-rules.md`** : règles **spécifiques ajoutées à la main** par le
  responsable du projet — voir [`rules/README.md`](rules/README.md).

> **Trois emplacements « rules » à ne pas confondre :**
> `business-rules/<dom>.md` = règles **métier** `[BR-…]` ·
> `technical-rules/<dom>.md` = conventions techniques **générales** du domaine ·
> `rules/<dom>-rules.md` = règles **spécifiques** ajoutées manuellement.
>
> À distinguer aussi de `.claude/rules/` (à la racine du projet) : celles-ci portent
> les règles de **gestion de la méthode SDD** et sont chargées automatiquement par
> Claude Code ; `_docs/guidelines/` est un **référentiel documentaire** lu à la demande.

### 3. `specs/` — le quoi, par feature
**Une seule spec active à la fois** hors `archives/`. Cycle de vie d'une spec :

```
WIP-feat-<ticket>-ticket.md   →   feat-<ticket>-ticket.md   →   archives/
        (status: wip)               (status: validated)        (feature soumise)
```

À la soumission de la MR (`/clara-app-ai-dev-plugin:sdd-submit`), la spec est déplacée dans
`archives/`. Des **fichiers de travail** (préfixés par un point, **gitignorés**)
accompagnent le parcours sans être versionnés :
`.plan-<ticket>.md` (checklist d'implémentation, reprise) et
`.legacy-commits.md` (journal des commits du parcours legacy).

## Règle d'or — taxonomie `[BR-…]`

Chaque règle métier porte un identifiant unique par domaine : `[BR-AUTH-LOCKOUT]`,
`[BR-PAY-CAPTURE]`… **Aucun code ne doit être généré s'il contredit ou ignore un
identifiant existant.** Tout `[BR-…]` doit figurer dans sa **feuille de domaine**
`business-rules/<domaine>.md` (registre canonique du domaine) **et** dans la matrice
de traçabilité ; son domaine apparaît dans l'index `business-rules.md`.

## Qui écrit quoi (commandes SDD)

| Document | Alimenté par |
|----------|--------------|
| `architecture/*`, structure `_docs/` | `/clara-app-ai-dev-plugin:sdd-init`, puis à la main |
| `glossary.md` | `/clara-app-ai-dev-plugin:sdd-spec` / `:sdd-legacy` (au fil des termes) |
| `architecture/patterns.md` | `/clara-app-ai-dev-plugin:sdd-legacy` / `:sdd-implement`, puis à la main |
| `architecture/design-system.md` | ticket fondateur « Socle design system » via `:sdd-implement`, puis accrétion au fil des features UI |
| `guidelines/frontend-rules*` | `/clara-app-ai-dev-plugin:sdd-spec` / `:sdd-implement` (features à incidence UI) |
| `architecture/api-design.md` | décision d'archi / *enabler* « Socle d'API » via `:sdd-implement`, puis accrétion (surface OpenAPI : générée depuis le code) |
| `specs/feat-*` | `/clara-app-ai-dev-plugin:sdd-spec` (création), `/clara-app-ai-dev-plugin:sdd-submit` (archivage) |
| `guidelines/business-rules*`, `traceability-matrix.md` | `/clara-app-ai-dev-plugin:sdd-spec` / `:sdd-implement` / `:sdd-legacy` |
| `guidelines/authorization.md` | `/clara-app-ai-dev-plugin:sdd-spec` / `:sdd-implement` / `:sdd-legacy` |
| `guidelines/common-pitfalls*` | `/clara-app-ai-dev-plugin:sdd-implement` (après un bug), puis à la main |
| `architecture/legacy-*`, journal de commits | `/clara-app-ai-dev-plugin:sdd-legacy` |
| `architecture/reverse-*`, inventaire de domaines | `/clara-app-ai-dev-plugin:sdd-reverse-eng` (code sans git/JIRA — baseline inférée) |
| `guidelines/rules/*` | **le responsable du projet, à la main** |

> Référence méthodologique complète : skill `sdd-methodology`. Conventions des
> identifiants : skill `business-rules-taxonomy`.
