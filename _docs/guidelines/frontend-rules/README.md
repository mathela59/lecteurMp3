# `frontend-rules/` — Conventions front-end par domaine

Un fichier par domaine (`auth.md`, `dashboard.md`…), déclaré dans
[`../../architecture/domains.md`](../../architecture/domains.md). L'index
[`../frontend-rules.md`](../frontend-rules.md) y renvoie.

> **Périmètre :** conventions d'**assemblage d'interface** du domaine (structure des
> écrans, composants employés, formulaires, états, a11y spécifique). Le **socle
> visuel partagé** (tokens, composants canoniques) vit dans
> `../../architecture/design-system.md` ; les **conventions de code générales**
> (plutôt back) dans `../technical-rules/<domaine>.md`.

Gabarit minimal d'un fichier `<domaine>.md` :

```markdown
# Règles front-end — <Domaine>

## Écrans / pages du domaine
- …

## Composants employés (design system) / créés
- … (tout composant nouveau réutilisable → consigner dans design-system.md)

## Formulaires & états
- …

## Accessibilité spécifique au domaine
- … (si contractuelle/métier → aussi une [BR-…])

## Contrats d'interface consommés
- types/API de la spec
```
