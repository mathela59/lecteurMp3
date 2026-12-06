# Règles métier — Index des domaines

> **Index des domaines.** Le **détail et le registre canonique** des règles
> `[BR-<DOMAINE>-<SLUG>]` vivent dans `business-rules/<domaine>.md` — **un fichier par
> domaine** déclaré dans [`../architecture/domains.md`](../architecture/domains.md).
> L'unicité des identifiants se vérifie **par domaine**, dans le fichier du domaine.
> **Aucun code ne doit contredire ou ignorer une règle de ces feuilles.**
> Conventions : voir la skill `business-rules-taxonomy`.

## Domaines

| Domaine | Code | Description | Règles | Actives | Inactives | Feuille |
|---------|------|-------------|:------:|:-------:|:---------:|---------|
| _aucun domaine n'a encore de règle `[BR-…]` (2026-12-06)_ | | | 0 | 0 | 0 | |

> Les décisions déjà prises (version ID3 conservée, nouveaux tags en v2.3, préservation des
> données de l'appli lors de la synchro…) sont consignées en règles techniques ou dans
> `architecture/` ; elles deviendront des `[BR-…]` via `/clara-app-ai-dev-plugin:sdd-spec`
> des tickets concernés (GIRA-10, GIRA-48…).

> **Compteurs** : `Règles` = nombre total d'entrées `[BR-CODE-*]` de la feuille du
> domaine ; `Actives` / `Inactives` selon le **Statut** de chaque règle (actif vs
> retiré). À tenir à jour à chaque création ou retrait de règle (au plus tard à
> l'export Confluence — étape 7).
>
> Liste canonique des domaines et préfixes : [`../architecture/domains.md`](../architecture/domains.md).
> Correspondance règle ↔ code : [`traceability-matrix.md`](traceability-matrix.md).
