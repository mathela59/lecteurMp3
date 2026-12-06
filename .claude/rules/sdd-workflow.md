# Règle — Cycle Spec-Driven Development (SDD)

> Règle de projet chargée au lancement (`.claude/rules/`). Méthodologie complète :
> skill `sdd-methodology` du plugin clara-app-ai-dev.

## Règle d'or

**« Si ce n'est pas dans la spec, ce n'est pas codé. »** Tout code doit dériver
d'une spec `_docs/specs/feat-[id]-ticket.md` en `status: validated`, elle-même
issue d'un ticket JIRA.

## Avant de coder

1. Lis les guidelines du **domaine concerné** (cf. `_docs/architecture/domains.md`) :
   `_docs/guidelines/technical-rules/<domaine>.md`,
   `_docs/guidelines/business-rules/<domaine>.md`,
   `_docs/guidelines/common-pitfalls/<domaine>.md` (anti-patterns `[PIT-…]` à ne pas
   reproduire), **si la feature touche l'UI** `_docs/guidelines/frontend-rules/<domaine>.md`,
   et le cas échéant `_docs/guidelines/rules/<domaine>-rules.md`
   (règles ajoutées à la main).
2. Vérifie les **transverses** : droits d'accès `_docs/guidelines/authorization.md`,
   patterns adoptés `_docs/architecture/patterns.md`, vocabulaire `_docs/glossary.md`,
   la **stratégie de suppression** des entités touchées (`_docs/architecture/data-model.md`),
   — côté UI — le **socle design system** (tokens, composants canoniques, a11y)
   `_docs/architecture/design-system.md`, et — si une API est exposée/modifiée — le
   **socle de design d'API** (versioning, réponse/erreur, pagination, statuts, auth)
   `_docs/architecture/api-design.md`.
3. **Ne génère pas de code avant validation de la spec par le dev** (et du plan
   s'il y en a un).

## Le cycle (composable, pas un rail obligatoire)

La méthode propose, elle n'impose pas. On adapte la profondeur à la taille du ticket :

- **Chemin court (défaut)** : `/clara-app-ai-dev-plugin:sdd-spec` → `/clara-app-ai-dev-plugin:sdd-implement`.
- **Chemin complet (gros sujets / legacy)** :
  `/clara-app-ai-dev-plugin:sdd-spec → /clara-app-ai-dev-plugin:sdd-plan → /clara-app-ai-dev-plugin:sdd-implement → /clara-app-ai-dev-plugin:sdd-verify → (revue) → /clara-app-ai-dev-plugin:sdd-submit → /clara-app-ai-dev-plugin:sdd-review-mr (jusqu'au merge) → /clara-app-ai-dev-plugin:sdd-export-confluence`.
  Un plan `sdd-plan` existant fait basculer automatiquement `sdd-verify` sur la
  vérification complète (`sdd-verify-full` — spec, règles métier, design system,
  API, lint, type-check) au lieu de la version rapide (lint + tests).

Ce qui reste **non négociable** quel que soit le chemin : la règle d'or, le respect
des `[BR-…]`, et la validation du dev avant de coder.

## La mémoire est sur le disque

Le contexte d'une session finit toujours par être compacté — d'autant plus vite qu'on
enchaîne les tickets. Les **artefacts écrits sont la seule mémoire qui survit**. Avant
d'agir, **relis l'artefact** : spec et son frontmatter, `business-rules/<domaine>.md`,
matrice de traçabilité, glossaire, `git log`. Ne te fie jamais à « je m'en souviens »
ni à un rapport produit plus tôt dans la conversation. Symétriquement : une décision
non écrite dans `_docs/` **au moment où elle est prise** est perdue, pas « à reprendre
plus tard ».

## Une session par étape

Le contexte d'une session est **refacturé à chaque appel** : son coût croît avec le
carré de sa longueur. Après une étape du cycle — spec, plan, implémentation,
vérification —, reprends dans une **session neuve** (`/clear`). C'est sans perte :
l'état vit sur le disque (spec et son frontmatter, plan coché, commits poussés,
rapports), et le rappel de démarrage redonne le ticket en cours et la commande à
relancer. En cours d'implémentation, même règle tous les ~4 étapes.

## Le travail vit sur `origin`

La branche de feature est créée **et poussée** dès la spec validée, et chaque étape
d'implémentation terminée donne lieu à un **commit de checkpoint poussé**
(`chore: wip <TICKET> étape N/M — … [skip ci]`). Un poste qui tombe ne fait jamais
reprendre depuis le début : on repart du dernier checkpoint poussé. Ce qui n'est pas
sur `origin` n'est pas sauvegardé.

Si une divergence avec la spec devient nécessaire en cours d'implémentation,
**stoppe** et propose une mise à jour de la spec avant de continuer.
