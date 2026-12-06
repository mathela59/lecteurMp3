# Règles techniques — Tags ID3

> Source : spike GIRA-217, `spikes/id3-tags/RAPPORT.md` (phase 1 JVM et phase 2
> émulateur Android 16). Décisions **validées le 2026-12-06**. Pas encore de code de
> production : ces règles s'appliqueront au module `core/data`.

## Bibliothèque

- **jaudiotagger 3.0.1** (`libs.jaudiotagger`). **mp3agic est exclu** : ses trames
  ID3v2.4 portent un BOM interdit par la norme (RAPPORT, « Le problème de mp3agic »).

## Configuration obligatoire (une fois, avant toute manipulation)

```kotlin
TagOptionSingleton.getInstance().apply {
    isAndroid = true                               // avant toute pochette : évite ImageIO
    iD3V2Version = ID3V2Version.ID3_V23            // version des tags CRÉÉS
    id3v23DefaultTextEncoding = TextEncoding.UTF_16
    id3v24DefaultTextEncoding = TextEncoding.UTF_8
    isResetTextEncodingForExistingFrames = true    // réencode aussi les trames existantes
}
```

- Pochettes créées avec `AndroidArtwork`, jamais `StandardArtwork`.
- Réduire au silence le `java.util.logging` de jaudiotagger (très bavard au niveau INFO).
- **Pourquoi toujours l'Unicode :** sans ces réglages, jaudiotagger écrit en ISO-8859-1 dès
  que le texte le permet, ce qui est ambigu pour les lecteurs qui devinent le jeu de
  caractères. Coût mesuré : écriture d'environ 6,5 ms par fichier contre 2,4 ms (émulateur),
  négligeable.

## Version d'écriture

- **Garder la version existante du fichier** (v2.3 reste v2.3) ; pas de conversion
  automatique en v2.4.
- Fichier sans tag (ou ID3v1 seul) : créer un tag **v2.3 en UTF-16**.
- Une conversion volontaire se fait explicitement : `mp3File.iD3v2Tag = ID3v24Tag(mp3File.iD3v2Tag)`.

## Écriture sûre

- Écrire dans une copie temporaire **dans le même dossier**, nommée `.<nom>.tmp.mp3`
  (l'extension `.mp3` est obligatoire), puis remplacer par `Files.move` atomique
  (validé sur `/sdcard` FUSE).
- Après écriture : `MediaScannerConnection.scanFile` pour que le MediaStore relise le fichier.
- Les données audio (trames, en-tête Xing/LAME) doivent rester identiques — vérifiable
  par empreinte SHA-256 des trames.

## Lecture des métadonnées

- Champs indexés depuis le MediaStore : titre, artiste, album, artiste de l'album, genre,
  pochette — fiables, accents et CJK compris, en v2.3 comme en v2.4 (vérifié sur émulateur
  Android 16).
- **Compositeur** : à lire avec jaudiotagger, pas depuis le MediaStore
  (cf. [PIT-TAG-COMPOSER-MOJIBAKE]).

## Build release

- Ajouter à `app/proguard-rules.pro` les règles de `spikes/id3-tags/proguard-jaudiotagger.pro`
  (prévu par GIRA-218).

## Règles métier liées

- Aucune `[BR-…]` à ce jour. Candidates, à formaliser par `sdd-spec` sur GIRA-10 :
  conservation de la version ID3 existante, création des nouveaux tags en v2.3, annulation
  possible de la dernière modification (copie de l'original, GIRA-225).

## Anti-patterns du domaine

- Voir [`../common-pitfalls/tag.md`](../common-pitfalls/tag.md) : [PIT-TAG-MINIFY-STRIPS-REFLECT],
  [PIT-TAG-COMPOSER-MOJIBAKE], [PIT-TAG-VERSION-NOT-CONVERTED],
  [PIT-TAG-TMP-LOSES-EXTENSION], [PIT-TAG-ARTWORK-IMAGEIO-CRASH].
