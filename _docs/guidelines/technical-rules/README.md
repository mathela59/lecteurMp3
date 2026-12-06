# `technical-rules/` — Conventions techniques par domaine

Un fichier par domaine (`auth.md`, `pay.md`…), déclaré dans
[`../../architecture/domains.md`](../../architecture/domains.md). L'index
[`../technical-rules.md`](../technical-rules.md) y renvoie.

> **Périmètre :** conventions techniques **générales** du domaine (normes de code,
> structure, patterns attendus). Pour les règles **spécifiques ajoutées à la main**
> par le responsable du projet, voir `../rules/<domaine>-rules.md`.
>
> **Pièges issus d'un bug réel** (retour d'expérience reproductible) : ils ne vont
> **pas** ici mais dans `../common-pitfalls/<domaine>.md` (`[PIT-…]`). Ce fichier
> ne porte que la **norme a priori** ; les anti-patterns *a posteriori* ont leur
> propre catalogue.

Gabarit minimal d'un fichier `<domaine>.md` :

```markdown
# Règles techniques — <Domaine>

## Conventions de code du domaine
- …

## Structure / organisation
- …

## Règles métier liées
- [BR-<DOMAINE>-<SLUG>] — voir ../business-rules/<domaine>.md

## Anti-patterns du domaine
- [PIT-<DOMAINE>-<SLUG>] — voir ../common-pitfalls/<domaine>.md (REX reproductibles)
```
