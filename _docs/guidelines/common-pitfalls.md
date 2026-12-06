# Pièges courants — Index des domaines (anti-patterns / REX)

> **Index des domaines.** Le **détail et le registre canonique** des anti-patterns
> `[PIT-<DOMAINE>-<SLUG>]` vivent dans `common-pitfalls/<domaine>.md` — **un fichier par
> domaine** déclaré dans [`../architecture/domains.md`](../architecture/domains.md).
> L'unicité des identifiants se vérifie **par domaine**, dans le fichier du domaine.
>
> **Frontière avec `technical-rules` :**
> - `technical-rules/<dom>.md` = la **norme** *a priori* (« voici comment on code »).
> - `common-pitfalls/<dom>.md` = le **retour d'expérience** *a posteriori*, né d'un
>   **bug réel et reproductible** (« voici ce qui a cassé, ne le refais pas »).
>
> En cas de doute : si l'entrée généralise une convention, elle va dans
> `technical-rules` ; si elle documente une erreur déjà commise et son correctif,
> elle va ici. Conventions des identifiants `[PIT-…]` : skill `business-rules-taxonomy`.

## Quand le consulter

- **Avant d'implémenter** (`/clara-app-ai-dev-plugin:sdd-implement`) : vérifier
  qu'aucun piège connu du domaine touché ne concerne le code à écrire.
- **À la vérification** (`/clara-app-ai-dev-plugin:sdd-verify-full`) : valider que le
  code produit ne reproduit pas un anti-pattern documenté.
- **Après un bug** : ajouter une entrée si le piège est **reproductible** et
  concerne un pattern réutilisé.

## Domaines

| Domaine | Code | Description | Pièges | Actifs | Inactifs | Feuille |
|---------|------|-------------|:------:|:------:|:--------:|---------|
| Tags ID3 | TAG | Lecture/écriture ID3 avec jaudiotagger, relecture par le MediaStore | 5 | 5 | 0 | [`common-pitfalls/tag.md`](common-pitfalls/tag.md) |

> **Compteurs** : `Pièges` = nombre total d'entrées `[PIT-CODE-*]` de la feuille du
> domaine ; `Actifs` / `Inactifs` selon le **Statut** (actif vs obsolète/résolu).
> Liste canonique des domaines : [`../architecture/domains.md`](../architecture/domains.md).
