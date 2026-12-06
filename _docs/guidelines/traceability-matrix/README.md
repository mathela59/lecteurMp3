# `traceability-matrix/` — Détail de la traçabilité par domaine

Un fichier par domaine (`auth.md`, `data.md`…), déclaré dans
[`../../architecture/domains.md`](../../architecture/domains.md), portant la
correspondance **Règle ↔ Code** des `[BR-<DOMAINE>-*]` du domaine.

> **L'index `../traceability-matrix.md`** n'est qu'un **tableau de couverture** par
> domaine (compteurs + lien). Le **détail des lignes** vit ici.
>
> Découpage **par domaine d'emblée**, même avec peu de lignes.

Format du tableau (dans `<domaine>.md`) :

| Règle | Description courte | Fichiers back | Fichiers front | Composants / écrans | Ticket |
|-------|--------------------|---------------|----------------|---------------------|--------|
| `[BR-AUTH-LOCKOUT]` | _… _ | `…` | `…` | _ex : LoginForm_ | TICKET-ID |

> **Une ligne par `[BR-…]`** du domaine. Tenir à jour **dans le même commit** que le
> code et que la feuille `business-rules/<domaine>.md`. La colonne « Composants /
> écrans » se renseigne pour les règles à incidence UI (tiret sinon). Voir la skill
> `business-rules-taxonomy`.
