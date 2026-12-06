# Glossaire métier — Langage ubiquitaire

> **Vocabulaire commun** du projet : chaque terme métier est défini **une fois**
> ici et employé tel quel dans les specs, les règles `[BR-…]`, le code et les
> échanges. Objectif : lever les ambiguïtés et aligner équipe, IA et tickets JIRA.
>
> Alimenté au fil du cycle SDD (`/clara-app-ai-dev-plugin:sdd-spec`,
> `/clara-app-ai-dev-plugin:sdd-legacy`) : tout terme métier nouveau ou ambigu
> rencontré est consigné ici.

## Conventions

- **Un terme = une entrée.** Définition courte, sans implémentation.
- Regrouper par **domaine** (cf. [`architecture/domains.md`](architecture/domains.md))
  quand le volume le justifie.
- Lier le terme aux règles qui le régissent (`[BR-…]`) et aux entités du
  [`modèle de données`](architecture/data-model.md) quand c'est pertinent.

## Termes

| Terme | Définition | Domaine | Voir aussi |
|-------|-----------|---------|------------|
| Morceau | Fichier MP3 local écouté comme musique. | LIB | |
| Livre audio | Œuvre parlée dont on mémorise la position d'écoute. Un livre = **un dossier de plusieurs fichiers** ou **un fichier unique** (GIRA-95). Distingué de la musique par la **classification** (voir ce terme). | BOOK | GIRA-94 |
| Chapitre | Subdivision navigable d'un livre audio. Deux sources : les **marqueurs ID3** `CHAP`/`CTOC` d'un fichier unique, ou **un fichier = un chapitre** pour un livre multi-fichiers (GIRA-106, GIRA-107). | BOOK | GIRA-105 |
| Reprise | Retour automatique à la dernière position d'écoute (fichier + position) d'un livre audio, avec un léger recul après une longue pause. La position d'un livre est conservée quand on écoute de la musique entre-temps. | BOOK | GIRA-99 |
| Minuteur de sommeil | Arrêt programmé de la lecture après une durée choisie **ou à la fin du chapitre**, avec baisse progressive du volume ; prolongeable en secouant le téléphone. | BOOK | GIRA-115 |
| Bibliothèque | Ensemble des fichiers audio du téléphone indexés par l'appli : lus via le MediaStore puis recopiés dans la base Room de l'appli, qui y ajoute ses propres données (type, position de reprise, écoutes, favori). | LIB | GIRA-2 |
| Classification musique / livre audio | Attribution du type « musique » ou « livre audio » à un fichier, selon des règles (dossiers audiobooks configurables, genre « Audiobook », durée) et avec reclassement manuel possible. Règles exactes à fixer en spec. | LIB | GIRA-54 |
| Synchronisation | Mise à jour incrémentale de la base de l'appli à partir du MediaStore (ajouts, modifications, suppressions), sans jamais perdre les données propres à l'appli. | LIB | GIRA-48 |
| Playlist | Liste ordonnée de morceaux composée par l'utilisateur ; importable et exportable en M3U/M3U8. | PLAYLIST | GIRA-5 |
| Playlist automatique | Playlist calculée par l'appli : Favoris, Plus écoutés, Récemment écoutés, Récemment ajoutés. | PLAYLIST | GIRA-137 |
| File d'attente | Suite des morceaux à lire, réordonnable, avec modes aléatoire et répétition (aucune, tout, un titre). Sauvegardée et restaurée entre deux sessions. | PLAY | GIRA-80, GIRA-85 |
| Mini-lecteur | Barre de lecture compacte, persistante en bas de l'appli au-dessus de la navigation. | PLAY | GIRA-92 |
| Signet | Position marquée dans un livre audio, avec une note facultative. | BOOK | GIRA-120 |
| Vitesse de lecture | Facteur de 0,5× à 3×, **mémorisé par livre**. | BOOK | GIRA-111 |
| Saut | Recul ou avance d'un nombre de secondes configurable (par défaut −15 s / +30 s) dans un livre audio. | BOOK | GIRA-113 |
| Profil d'égaliseur | Réglages d'effets audio distincts pour la musique et pour les livres audio, appliqués automatiquement selon ce qui est lu. | PLAY | GIRA-176 |
| Tag ID3 | Métadonnées embarquées dans un MP3 (titre, artiste, album, pochette…), en version ID3v1, v2.3 ou v2.4. | TAG | `technical-rules/tag.md` |
| Pochette | Image d'album embarquée dans le tag ID3. | TAG | `[PIT-TAG-ARTWORK-IMAGEIO-CRASH]` |
| Artiste de l'album | Artiste attribué à l'album entier (trame `TPE2`), distinct de l'artiste du morceau. | TAG | |
| Compositeur | Auteur de l'œuvre (trame `TCOM`) ; mal relu par le MediaStore s'il est accentué. | TAG | `[PIT-TAG-COMPOSER-MOJIBAKE]` |

> Termes issus du cadrage du 2026-12-06 (périmètre, backlog gira, spike GIRA-217). Les références `GIRA-n` renvoient aux tickets qui les définiront en détail ; les seuils précis (règles de classification, durées) sont à fixer dans les specs.
