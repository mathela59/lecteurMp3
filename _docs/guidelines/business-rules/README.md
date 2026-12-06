# `business-rules/` — Détail des règles métier par domaine

Un fichier par domaine (`auth.md`, `pay.md`…), déclaré dans
[`../../architecture/domains.md`](../../architecture/domains.md), regroupant les
règles `[BR-<DOMAINE>-*]` du domaine.

> **Cette feuille est le registre canonique du domaine** : elle porte le **détail**
> des règles `[BR-CODE-*]` **et** sert à **vérifier l'unicité des slugs** du domaine
> (à lire avant d'en créer un nouveau). L'index `../business-rules.md` n'est
> qu'une **vue d'ensemble des domaines** (description + compteurs + lien) ; il ne
> liste plus les règles une à une.
>
> **Identifiant = slug sémantique**, jamais un numéro : `[BR-AUTH-LOCKOUT]`, pas
> `[BR-AUTH-07]`. Un compteur suppose une séquence partagée — deux développeurs en
> parallèle attribueraient le même numéro à deux règles différentes, sans que git ne
> signale quoi que ce soit. Grammaire, slugs interdits et contrôle : skill
> `business-rules-taxonomy`.
>
> Découpage **par domaine d'emblée**, même avec peu de règles.

Format d'une entrée (dans `<domaine>.md`) :

```markdown
### [BR-AUTH-LOCKOUT] Verrouillage après 5 échecs

Après 5 tentatives de connexion échouées en 15 min, le compte est verrouillé
30 min. Le déverrouillage anticipé passe par le support.

- **Origine :** AUTH-123
- **Suppression / cycle de vie :** _obligatoire si la règle régit une entité —
  soft/hard delete, cascade, rétention ; sinon « s.o. »._ Aligné sur
  `../../architecture/data-model.md`.
- **Étendue par :** [BR-AUTH-UNLOCK-SUPPORT]  ← _si une règle l'étend ; omis sinon_
- **Statut :** actif
```

> **Une règle publiée ne se réécrit jamais.** Son énoncé est immuable au même titre
> que son identifiant : pour enrichir ou corriger un comportement déjà documenté, on
> **crée une nouvelle règle** qui référence la source — `Étend :` si les deux règles
> peuvent être vraies en même temps (la source reste active), `Remplace :` sinon (la
> source passe au statut `retiré`). Le lien est **bidirectionnel** : la source gagne
> `Étendue par :` / `Remplacée par :`, ce qui est la seule modification autorisée sur
> une règle publiée. Sans cette réciprocité, qui lit la source ignore l'extension.
> Détail et contrôle : skill `business-rules-taxonomy`.

Champs de liaison, tous facultatifs : `Étend :`, `Étendue par :`, `Remplace :`,
`Remplacée par :`.

> **Règle de suppression — non optionnelle.** Toute `[BR-…]` qui régit une entité
> doit expliciter sa **sémantique de suppression** (champ ci-dessus). C'est un manque
> d'audit fréquent : une règle qui crée/modifie une donnée sans dire ce qu'il advient
> à sa suppression est **incomplète**.

> Avant de coder/vérifier dans un domaine, **lire la feuille complète du domaine**,
> pas seulement le résumé de l'index. Voir la skill `business-rules-taxonomy`.
