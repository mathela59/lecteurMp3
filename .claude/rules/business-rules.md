# Règle — Taxonomie des règles métier [BR-…]

> Règle de projet chargée au lancement. Détails : skill `business-rules-taxonomy`.

## Principe

Les règles métier sont consignées **par domaine** dans
`_docs/guidelines/business-rules/<domaine>.md` (registre canonique du domaine) ;
`_docs/guidelines/business-rules.md` en est l'**index des domaines**. Chaque règle
porte un identifiant unique `[BR-<DOMAINE>-<SLUG>]` (ex. `[BR-AUTH-LOCKOUT]`) — un
**slug sémantique**, jamais un numéro de séquence : deux développeurs en parallèle
attribueraient le même numéro à deux règles différentes, sans conflit git visible.

**Aucun code ne doit contredire ou ignorer un identifiant `[BR-…]` existant.**
En cas de conflit détecté, stoppe et signale-le au dev.

## Obligations

- **Cohérence avant code** : vérifier qu'une nouvelle règle ne contredit pas une
  règle existante avant d'implémenter.
- **Nommage du slug** : 1 à 3 segments `A-Z0-9` de 3 caractères minimum, ≤ 24
  caractères, en anglais. Il nomme le **comportement** (`LOCKOUT`, `QUOTA-DAILY`),
  jamais une catégorie : `VALIDATION`, `CHECK`, `LIMIT`, `STATUS`, `DATA`, `RULE` &
  co. sont **interdits seuls** — ils sont la première cause de collision.
- **Unicité** : lire la feuille du domaine avant de créer un slug, puis vérifier —
  `"$CLAUDE_PLUGIN_ROOT/scripts/sdd-rule-id-check.sh" --check '[BR-AUTH-LOCKOUT]'`.
  (`$CLAUDE_PLUGIN_ROOT` est exportée par le hook de démarrage de session ; si elle est
  vide, utilise la « Racine du plugin » annoncée en début de session — jamais le script
  sans ce préfixe.)
  Ne jamais réutiliser un slug retiré.
- **Immuabilité** : une règle publiée est citée dans le code, la matrice, les MR et
  Confluence — **ni son identifiant ni son énoncé ne changent**. Ne réécris jamais une
  règle existante pour l'enrichir ou la corriger.
- **Faire évoluer une règle = en créer une nouvelle** qui référence la source :
  `Étend :` si les deux peuvent être vraies en même temps (la source reste active),
  `Remplace :` sinon (la source passe `retiré`). Ajoute la réciproque
  (`Étendue par :` / `Remplacée par :`) sur la source — c'est la **seule** modification
  autorisée sur une règle publiée. Le slug de la nouvelle règle nomme le comportement
  **ajouté** (`[BR-AUTH-UNLOCK-SUPPORT]`), jamais un suffixe de compteur.
- **Identifiants hérités** : les `[BR-<DOMAINE>-<NN>]` déjà présents (`[BR-AUTH-01]`)
  restent **valides à vie** et ne sont jamais renumérotés ; seules les **nouvelles**
  règles prennent un slug.
- **Co-commit** : si une règle évolue, sa feuille de domaine
  `business-rules/<domaine>.md` est modifiée dans **le même commit** que le code.
- **Traçabilité** : toute règle créée/modifiée met à jour la feuille de domaine
  `_docs/guidelines/traceability-matrix/<domaine>.md` (code ↔ fichiers front/back) et
  les compteurs de l'index `_docs/guidelines/traceability-matrix.md`.
