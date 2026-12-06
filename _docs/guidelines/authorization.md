# Autorisation — Droits & rôles par fonctionnalité

> **État lecteurMp3 (2026-12-06) :** application mono-utilisateur, sans compte ni rôle : les sections « Rôles » et « Matrice » ci-dessous (gabarit) sont **sans objet**. Les droits pertinents sont les **permissions Android** :
>
> | Permission | Usage | Comment elle est obtenue | Ticket |
> |---|---|---|---|
> | `MANAGE_EXTERNAL_STORAGE` (« accès à tous les fichiers ») | lire la bibliothèque, écrire les tags ID3 directement dans les fichiers, lire l'arborescence des dossiers | écran système des réglages, accordée une fois (acceptable car pas de Play Store) | GIRA-27 |
> | `POST_NOTIFICATIONS` | notification du lecteur | demande à l'exécution | GIRA-28 |
> | `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | service de lecture au premier plan (`foregroundServiceType="mediaPlayback"`, obligatoire sous Android 16) | déclaration dans le manifeste | GIRA-29 |
>
> Sans l'accès à tous les fichiers, l'appli affiche un état « permission manquante » (GIRA-67, GIRA-196) au lieu d'une bibliothèque vide.

> **Source de vérité des droits d'accès** : qui (rôle) peut faire quoi (action /
> fonctionnalité). La **matrice rôles × fonctionnalités** ci-dessous donne la vue
> d'ensemble ; chaque spec de feature documente en plus ses droits dans sa section
> « Droits & rôles » (cf. gabarit de spec).
>
> Tenue à jour à chaque feature touchant les accès. Vérifiée à
> `/clara-app-ai-dev-plugin:sdd-verify-full`. Toute règle d'accès **non triviale** est
> aussi une règle métier `[BR-…]` (et figure donc à la matrice de traçabilité).

## Rôles

| Rôle | Description | Hérite de |
|------|-------------|-----------|
| _ex: Admin_ | _Administration complète._ | _—_ |
| _ex: Utilisateur_ | _Accès à ses propres ressources._ | _—_ |

## Matrice rôles × fonctionnalités

> `✓` autorisé · `—` interdit · `self` limité à ses propres ressources.

| Fonctionnalité | Action | Admin | Utilisateur | Règle / ticket |
|----------------|--------|-------|-------------|----------------|
| _ex: Compte_ | _Créer_ | ✓ | — | `[BR-AUTH-ACCOUNT-CREATE]` |
| _ex: Compte_ | _Lire_ | ✓ | self | `[BR-AUTH-ACCOUNT-READ]` |
| _ex: Compte_ | _Supprimer_ | ✓ | — | `[BR-AUTH-ACCOUNT-PURGE]` |

## Principes transverses

- _Refus par défaut (deny-by-default) ; un accès non listé est interdit._
- _Le contrôle d'autorisation est appliqué côté back (pattern Guard, cf.
  [`../architecture/patterns.md`](../architecture/patterns.md))._
