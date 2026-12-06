# Modèle de données — Règles de la base de données

> **État lecteurMp3 (2026-12-06) :** aucune entité encore codée (pas de base Room). La section « Cible prévue » ci-dessous reprend le backlog ; elle sera remplacée par le modèle réel au fil des tickets (GIRA-42 en premier).

> ⚠️ **GABARIT — CE FICHIER N'EST PAS UNE BASE, C'EST UN EXEMPLE.**
> Toutes les valeurs ci-dessous (`_ex: Compte_`, `soft (anonymisation)`,
> `purge à 3 ans`, `BR-AUTH-ACCOUNT-PURGE`…) sont des **illustrations du
> format attendu**, pas des règles à reprendre telles quelles. Chaque projet
> cible a ses propres entités, ses propres modes de suppression et ses
> propres durées de rétention (contraintes métier/légales qui lui sont
> propres). **Ne jamais copier une valeur d'exemple dans une spec ou un
> `business-rules.md` réel** — renseigner ce tableau à partir du besoin
> réel du projet, ligne par ligne, entité par entité.

## Entités principales

### Cible prévue par le backlog (non codée, à confirmer en spec)

| Entité | Contenu | Source | Ticket |
|---|---|---|---|
| `Track` | miroir d'un fichier audio du MediaStore + données propres à l'appli : type (musique / livre audio), position de reprise, nombre d'écoutes, dernière écoute, favori | MediaStore + appli | GIRA-43, GIRA-44 |
| `Album`, `Artist`, `Folder` | regroupements dérivés des morceaux | MediaStore | GIRA-43 |
| `Book` | livre audio (dossier ou fichier unique), état d'avancement (non commencé, en cours, terminé), vitesse mémorisée | appli | GIRA-98, GIRA-111 |
| `Bookmark` | signet : livre, position, note facultative | appli | GIRA-121 |
| `Playlist`, `PlaylistEntry` | playlist et ses entrées ordonnées | appli | GIRA-128 |
| Table FTS4 | index de recherche (titre, artiste, album, artiste de l'album, genre, nom de fichier, dossier) | dérivée | GIRA-150 |
| Session de lecture | file, index, position courante | appli | GIRA-86 |

Hors Room (DataStore) : réglages, dossiers audiobooks, préréglages et profils d'égaliseur,
recherches récentes.

## Contraintes & invariants

_Unicité, intégrité référentielle, règles de validation au niveau données._

## Stratégie de suppression

> **Documentation obligatoire par entité** : ne jamais laisser le comportement de
> suppression implicite. Pour chaque entité, préciser :

| Entité | Mode (soft / hard) | Cascade (`onDelete`) | Rétention / RGPD | Règle |
|--------|--------------------|----------------------|------------------|-------|
| _ex: Compte_ | _soft (anonymisation)_ | _commandes conservées_ | _purge à 3 ans_ | `[BR-AUTH-ACCOUNT-PURGE]` |

**Contraintes déjà posées par le backlog** (à transformer en règles `[BR-…]` dans les specs) :
- un fichier disparu du disque ne doit pas faire perdre les données propres à l'appli
  rattachées à un fichier encore présent ; la synchro préserve position, favori, écoutes
  (GIRA-49) ;
- une entrée de playlist dont le fichier a disparu est marquée indisponible ou retirée
  (GIRA-130) ;
- aucune donnée personnelle ni réseau : pas d'enjeu RGPD, la rétention suit la présence
  des fichiers sur le téléphone.

- **Soft delete** : marqueur (`deletedAt`…) plutôt que suppression physique quand
  l'historique ou la traçabilité comptent.
- **Cascade** : expliciter `onDelete` pour chaque relation (éviter `[PIT-…]`
  cascade non maîtrisée — cf. `../guidelines/common-pitfalls/`).
- **Rétention** : durée de conservation et purge (obligations légales / RGPD).

## Migrations

_Stratégie de migration, versionnage du schéma._
