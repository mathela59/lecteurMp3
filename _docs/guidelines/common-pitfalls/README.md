# `common-pitfalls/` — Détail des pièges par domaine

Un fichier par domaine (`data.md`, `auth.md`…), déclaré dans
[`../../architecture/domains.md`](../../architecture/domains.md), regroupant les
anti-patterns `[PIT-<DOMAINE>-*]` du domaine.

> **Cette feuille est le registre canonique du domaine** : elle porte le **détail**
> des pièges `[PIT-CODE-*]` **et** sert à **vérifier l'unicité des slugs** du domaine.
> Le slug nomme **le piège**, pas la bonne pratique (`[PIT-DATA-CASCADE-DELETE]`) —
> même grammaire que les règles, voir la skill `business-rules-taxonomy`.
> L'index `../common-pitfalls.md` n'est qu'une **vue d'ensemble des domaines**
> (description + compteurs + lien) ; il ne liste plus les pièges un à un.
>
> Découpage **par domaine d'emblée**, même avec peu d'entrées.
>
> **Frontière avec `technical-rules` :** la norme *a priori* va dans
> `../technical-rules/<domaine>.md` ; ici, uniquement le **retour d'expérience**
> *a posteriori* né d'un **bug réel et reproductible**.

Format d'une entrée (dans `<domaine>.md`) :

```markdown
### [PIT-DATA-CASCADE-DELETE] Suppression en cascade non maîtrisée

**Piège :** un `DELETE` sur l'entité parente supprime silencieusement les
enregistrements liés (cascade ORM par défaut), provoquant des pertes de données.

**Bonne pratique :** expliciter la stratégie `onDelete` par relation ; préférer une
suppression logique (soft delete) quand l'historique compte ; couvrir le cas par un test.

- **Origine :** BUG-123 (reproductible)
- **Règles liées :** [BR-DATA-RETENTION] — si une règle métier est impactée, la matrice de
  traçabilité est mise à jour **dans le même commit**.
- **Statut :** actif
```

> Avant de coder/vérifier dans un domaine, **lire la feuille complète** des pièges
> du domaine, pas seulement le résumé de l'index. Voir la skill `business-rules-taxonomy`.
