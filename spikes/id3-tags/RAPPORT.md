# Spike GIRA-217 — bibliothèque d'édition des tags ID3

Date : 2026-12-06. Comparaison de **jaudiotagger 3.0.1** et **mp3agic 0.9.1** (dernières versions publiées sur Maven Central).

## Verdict

**jaudiotagger est retenu**, à quatre conditions :

1. activer le mode Android : `TagOptionSingleton.getInstance().isAndroid = true`, et créer les pochettes avec `AndroidArtwork` ;
2. convertir explicitement le tag quand on veut changer de version (voir les pièges) ;
3. ajouter les règles R8 de `proguard-jaudiotagger.pro` ;
4. toujours écrire en Unicode (réglage donné dans la section Phase 2).

**mp3agic est écarté** : ses tags ID3v2.4 ne respectent pas la norme (détails plus bas).

Phase 1 (JVM, analyse statique, R8) et phase 2 (émulateur Android 16, build release minifié) terminées. Il reste une vérification rapide sur le Pixel lors de la première installation (GIRA-34).

## Résultats (phase 1)

| Test | jaudiotagger | mp3agic |
|---|---|---|
| Lecture d'un tag v2.3 écrit par lame (accents, pochette) | OK | OK |
| Écriture complète en v2.4 (Unicode `Œuvre « été » — 日本語 ✓`, pochette) | OK | **KO**, BOM parasite |
| Écriture complète en v2.3 | OK | non testé (mp3agic écrit en v2.4) |
| Création d'un tag sur un fichier qui n'en a pas | OK | **KO**, BOM parasite |
| Fichier avec un tag ID3v1 seul : lecture, puis ajout d'un v2.4 | OK | non testé |
| VBR : en-tête Xing/LAME conservé, donc lecture gapless intacte | OK | OK pour Xing, KO pour le BOM |
| Suppression de la pochette | OK | non testé |
| Écriture sûre (copie temporaire, puis remplacement atomique) | OK | sans objet, mp3agic écrit toujours un nouveau fichier |
| Données audio inchangées après écriture (empreinte SHA-256 des trames) | OK | OK |
| Relecture croisée par l'autre bibliothèque | OK | **KO** |
| Performances sur 200 fichiers (JVM du poste de dev) | lecture 0,3 ms, écriture 0,3 ms par fichier | 0,2 ms / 0,4 ms |

### Le problème de mp3agic

Dans une trame `TIT2` qu'il écrit, l'octet d'encodage vaut `02`, ce qui signifie UTF-16BE **sans** BOM d'après la norme ID3v2.4. Le texte commence pourtant par `FE FF`. Les lecteurs qui suivent la norme affichent alors un caractère invisible en tête de chaque titre. Il faut s'attendre au même problème avec le MediaStore d'Android. La bibliothèque n'a pas été mise à jour depuis 2017.

## Compatibilité Android

- **Analyse statique (`jdeps`)** : jaudiotagger dépend de `java.desktop`, mais seulement dans les classes d'image (`StandardArtwork`, `ImageHandler`, `Images`), le format WMA (`tag.asf`) et des classes de test. Aucune n'est utile pour le MP3 en mode Android.
- **Classes chargées pendant les tests** (`-Xlog:class+load`) : aucune classe `java.awt`, `javax.imageio` ni `javax.swing` n'a été chargée.
- **R8 avec l'`android.jar` de l'API 37** : il ne manque que 3 classes, `ImageIO`, `BufferedImage` et `ImageInputStream`. Toutes sont dans les chemins d'image évités, d'où les `-dontwarn`.
- **R8 sans règles de conservation** : jaudiotagger est **complètement cassé** (0 test sur 9), car il instancie les trames et les types de données par réflexion. C'est un piège à noter dans le catalogue des pièges.
- **R8 avec `proguard-jaudiotagger.pro`** : 9 tests sur 9 passent. On garde 223 des 610 classes de la bibliothèque, soit environ 930 Ko de classes au total contre 1,2 Mo avec un `keep` global.

> Le passage R8 a été vérifié en sortie classfile sur la JVM. C'est une bonne approximation, mais ce n'est pas une exécution ART : la phase 2 doit le confirmer.

## Pièges relevés

1. **La version d'un tag existant ne change pas** : `TagOptionSingleton.iD3V2Version` ne s'applique qu'aux tags créés. Pour changer la version, il faut convertir : `mp3File.iD3v2Tag = ID3v24Tag(mp3File.iD3v2Tag)`.
2. **Le fichier temporaire doit garder l'extension `.mp3`** : jaudiotagger choisit son lecteur d'après l'extension. Exemple de nom : `.nom.tmp.mp3`.
3. **Il faut `isAndroid = true` avant toute manipulation de pochette**, sinon `StandardArtwork` appelle `ImageIO`, qui n'existe pas sur Android.
4. **Il faut faire taire les logs** (`java.util.logging`) : jaudiotagger écrit beaucoup au niveau INFO.

## Décision : la version d'écriture (validée le 2026-12-06)

**On garde la version existante du fichier.** On modifie le moins possible, et les fichiers v2.3, le cas le plus fréquent, restent lisibles par les autoradios et les logiciels anciens. Pas de conversion automatique en v2.4.

Pour les fichiers sans tag, on crée un tag **v2.3** en UTF-16, la version la plus largement lue (`TagOptionSingleton.iD3V2Version = ID3_V23`).

## Phase 2 : émulateur Android 16 (API 36), build release minifié

Appli de test : `spikes/id3-tags-android` (APK release de 687 Ko, minifié par R8 avec `proguard-jaudiotagger.pro`). Les fixtures sont poussées dans `/sdcard/Music/spike/src/`, avec l'accès à tous les fichiers accordé via `appops`.

| Test | Résultat |
|---|---|
| Build minifié (classes renommées par R8) | confirmé |
| Lecture du tag lame | OK |
| Modification en gardant la version existante (v2.3) | OK, audio intact |
| Conversion explicite en v2.4 | OK |
| Fichier sans tag : création en v2.3 | OK |
| Fichier ID3v1 seul : ajout d'un v2.3 | OK |
| VBR : en-tête Xing/LAME conservé | OK |
| Suppression de la pochette | OK |
| Écriture sûre : `Files.move` atomique sur `/sdcard` (FUSE) | OK |
| Performances sur 50 fichiers dans `/sdcard` | lecture de 1,5 à 2,3 ms, écriture de 2,4 à 6,5 ms par fichier |
| Rescan `MediaScannerConnection.scanFile` | OK |
| MediaStore et `MediaMetadataRetriever` : titre, artiste, album, artiste de l'album, genre, pochette | OK, CJK et accents compris |
| MediaStore et `MediaMetadataRetriever` : **compositeur** | **KO en v2.3** : « Inès » est relu « Inčs » |

### Anomalie Android sur le compositeur

Le décodeur de métadonnées d'Android (`MediaMetadataRetriever`, que le MediaStore utilise aussi) décode mal le champ **compositeur** (`TCOM`) quand il contient des accents :

- en v2.3, que la trame soit écrite en ISO-8859-1 ou en UTF-16 avec BOM, ce qui est pourtant conforme à la norme ;
- en v2.4 quand la trame est en ISO-8859-1.

Seul le cas **v2.4 en UTF-8** est relu correctement. Les autres champs accentués (album, genre, etc.) sont relus correctement dans tous les cas. Le défaut vient d'Android, pas de jaudiotagger : les octets écrits ont été contrôlés.

Conséquences pour le projet :
- le compositeur ne fait pas partie des champs indexés depuis le MediaStore (GIRA-39), donc pas d'impact immédiat ;
- si l'appli affiche un jour le compositeur, il faudra le lire avec jaudiotagger et non depuis le MediaStore. C'est un piège à noter dans le catalogue des pièges ;
- la politique « garder la version existante » est maintenue.

### Réglage recommandé : toujours écrire en Unicode

```kotlin
TagOptionSingleton.getInstance().apply {
    isAndroid = true
    iD3V2Version = ID3V2Version.ID3_V23            // tags créés
    id3v23DefaultTextEncoding = TextEncoding.UTF_16
    id3v24DefaultTextEncoding = TextEncoding.UTF_8
    isResetTextEncodingForExistingFrames = true    // réencode aussi les trames existantes
}
```

Sans ce réglage, jaudiotagger écrit en ISO-8859-1 dès que le texte le permet, et c'est ambigu pour les lecteurs qui devinent le jeu de caractères. Avec lui, les fichiers v2.4 sont relus parfaitement par Android. L'écriture est un peu plus lente (6,5 ms contre 2,4 ms par fichier), ce qui reste négligeable.

### Reste à faire

Une vérification rapide sur le Pixel lors de la première installation de l'appli (GIRA-34) : rejouer `spikes/id3-tags-android` sur le téléphone.

## Reproduire

```bash
python3 tools/make_fixtures.py fixtures   # nécessite lame
./gradlew run copyLibs                    # tests + copie des jars dans build/libs-deps

# Phase 2 (émulateur ou téléphone branché)
cd ../id3-tags-android && ./gradlew :app:assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
adb shell mkdir -p /sdcard/Music/spike/src && adb push ../id3-tags/fixtures/. /sdcard/Music/spike/src/
adb shell appops set --uid spike.id3 MANAGE_EXTERNAL_STORAGE allow
adb shell am start -n spike.id3/.MainActivity --ez unicode true
adb logcat -s SPIKE:I
```
