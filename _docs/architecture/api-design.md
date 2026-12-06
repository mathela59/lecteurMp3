# Design d'API — Socle de contrat d'interface (le « comment on expose l'API »)

> **État lecteurMp3 (2026-12-06) :** pas d'API réseau — l'appli n'expose ni ne consomme de service distant. Les sections 1 à 8 ci-dessous (gabarit REST) sont **sans objet**.
>
> Le seul contrat d'interface est celui du **`MediaLibraryService` Media3**, consommé par la notification, le widget, Android Auto et l'Assistant. Cible prévue par le backlog (à figer dans les specs) :
>
> | Élément | Cible | Ticket |
> |---|---|---|
> | Racines de navigation (`onGetLibraryRoot`) | 4 onglets max : Récents, Musique, Audiobooks, Playlists | GIRA-187 |
> | Enfants (`onGetChildren`) | artistes, albums, dossiers, livres, playlists ; grille pour albums et livres, liste pour titres | GIRA-188, GIRA-189 |
> | Résolution des éléments (`onAddMediaItems` / `onSetMediaItems`) | lire la liste parente à partir de l'élément choisi | GIRA-193 |
> | Recherche (`onSearch` / `onGetSearchResult`) | index FTS, partagé avec la recherche vocale | GIRA-165 |
> | Commandes personnalisées | sauts −15 s / +30 s, chapitre précédent/suivant, vitesse (livres audio) | GIRA-114, GIRA-195 |
> | Reprise système (`onPlaybackResumption`) | relancer la dernière session | GIRA-88 |
> | Pochettes | URI `content://` servies par un `ContentProvider` lisible par Android Auto | GIRA-190 |

> Référentiel **stable** des conventions d'API exposées aux clients (front, services
> tiers) : style, versioning, format de réponse et d'erreur, pagination, statuts HTTP,
> authentification, idempotence. C'est le **contrat de couplage** entre le back et ses
> consommateurs — le pendant, côté interface *front↔back*, de [`patterns.md`](patterns.md)
> (patterns internes du code).
>
> **À distinguer de :**
> - `../guidelines/technical-rules/` = la **norme de code** générale (formatage, nommage,
>   structure) ; les conventions d'API **propres à un domaine** y sont déclinées
>   (section « API » de `technical-rules/<domaine>.md`).
> - La section **« Contrats d'interface »** de chaque spec = le **contrat ponctuel**
>   d'une feature (tel endpoint, tel schéma), lié au ticket et archivé. **Ici** = les
>   **invariants transverses** que tout contrat de feature doit respecter.

> **D'où vient ce document ?** Il n'est **pas** rempli par `/clara-app-ai-dev-plugin:sdd-init`
> (qui ne pose que ce gabarit vide). Son socle est arrêté **tôt** — décision
> d'architecture ou *enabler* « Socle d'API » traité par le cycle SDD — puis il
> **grandit par accrétion** : chaque feature qui introduit une convention transverse
> nouvelle l'inscrit ici. **La surface d'API agrégée (OpenAPI/Swagger) n'est PAS
> maintenue à la main ici** : elle est **générée depuis le code** (décorateurs du
> framework) pour rester l'unique source de vérité ; ce fichier ne porte que les
> **règles de design**, pas l'inventaire des endpoints.

## 1. Style & principes

- **Style** : _REST orienté ressources / GraphQL / RPC — choix et périmètre._
- **Granularité** : _ressources, sous-ressources, actions hors-CRUD._
- **Nommage** : _ressources au pluriel, `kebab-case` / `camelCase`, cohérence des champs._

## 2. Versioning

- **Stratégie** : _ex. préfixe `/v1`, en-tête, ou date._
- **Compatibilité** : _ce qui constitue un *breaking change*, politique de dépréciation._

## 3. Format de réponse & statuts HTTP

- **Enveloppe** : _structure standard d'une réponse (données, métadonnées) — ou « brut »._
- **Statuts** : _usage normalisé (200/201/204, 400/401/403/404/409, 422, 5xx)._
- **Dates & types** : _format des dates (ISO 8601 UTC), montants, identifiants._

## 4. Format d'erreur standard

> Une **seule** forme d'erreur pour toute l'API (opposable en vérification).

```jsonc
// Exemple de gabarit d'erreur à figer pour le projet
{
  "error": {
    "code": "RESOURCE_NOT_FOUND",   // code stable, documenté
    "message": "…",                  // message lisible
    "details": []                     // erreurs de validation champ par champ
  }
}
```

## 5. Pagination, filtrage, tri

- **Pagination** : _offset/limit, curseur… + format des métadonnées (total, page suivante)._
- **Filtrage / tri** : _conventions de paramètres de requête._

## 6. Authentification & en-têtes

- **Auth** : _schéma (Bearer/JWT, session…), en-tête attendu, portée des scopes._
- **En-têtes** : _corrélation/traçage, `Content-Type`, idempotency-key le cas échéant._
- _Tout contrôle d'accès reste aligné sur [`../guidelines/authorization.md`](../guidelines/authorization.md) ; un accès non trivial est aussi une `[BR-…]`._

## 7. Idempotence & effets de bord

- _Méthodes idempotentes vs non ; clé d'idempotence pour les créations sensibles._
- _Effets de bord asynchrones, événements émis (le cas échéant)._

## 8. Documentation vivante

- **Source de vérité de la surface** : _OpenAPI **généré depuis le code** (ex. Swagger),
  publié/versionné en CI — jamais recopié à la main ici._
- _Ce socle ne porte que les **règles de design** ; le contrat de chaque feature vit
  dans sa spec (`specs/feat-*`, section « Contrats d'interface »)._
