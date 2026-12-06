# Règles par domaine — propres au projet de destination

> **Niveau 2 (projet).** Ces règles appartiennent au **projet de destination** et
> sont maintenues à la main par le responsable du projet — le plugin ne les
> fournit pas. À ne pas confondre avec `.claude/rules/`, qui porte les règles de
> **gestion du plugin / méthode SDD** (niveau 1, livrées par `/clara-app-ai-dev-plugin:sdd-init`).

Un fichier par domaine fonctionnel : `auth-rules.md`, `pay-rules.md`, etc.

> **À distinguer des deux autres emplacements par domaine :** ici, ce sont des
> règles **spécifiques ajoutées à la main** (cas particuliers, garde-fous projet)
> — pas les conventions techniques générales (`../technical-rules/<domaine>.md`)
> ni les règles métier `[BR-…]` (`../business-rules/<domaine>.md`).

Chaque fichier contient, selon le besoin du projet, des **règles « au sens Claude
Code »** ajoutées manuellement par le responsable : garde-fous spécifiques, cas
limites, contraintes propres au projet non couvertes par le référentiel standard.

> Si le responsable souhaite que Claude Code charge automatiquement une de ces
> règles, il la place (ou la duplique) dans `.claude/rules/` du projet, avec un
> frontmatter `paths:` pour la cibler. Ici, dans `_docs/guidelines/rules/`, elles
> servent de référentiel documentaire et sont lues à la demande par la méthode SDD.

Gabarit minimal d'un fichier `<domaine>-rules.md` :

```markdown
# Règles — <Domaine>

## Conventions spécifiques au domaine
- …

## Pièges connus / cas limites
- …

## Règles métier liées
- [BR-<DOMAINE>-<SLUG>] — …
```
