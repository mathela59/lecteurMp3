# Pièges courants — Tags ID3

> Registre canonique des pièges `[PIT-TAG-*]`. Tous reproduits pendant le spike GIRA-217
> (`spikes/id3-tags/RAPPORT.md`), en JVM ou sur émulateur Android 16.

### [PIT-TAG-MINIFY-STRIPS-REFLECT] jaudiotagger cassé par R8 sans règles de conservation

**Piège :** jaudiotagger instancie trames et types de données par réflexion. En release
minifiée sans règles `-keep`, R8 retire ces classes : 0 test sur 9 passe.

**Bonne pratique :** reprendre `spikes/id3-tags/proguard-jaudiotagger.pro` dans
`app/proguard-rules.pro` (3 `-keep` ciblés + `-dontwarn` AWT/ImageIO/Swing) ; tester
l'écriture de tags sur un build release.

- **Origine :** spike GIRA-217, phase 1 (reproductible)
- **Règles liées :** aucune
- **Statut :** actif

### [PIT-TAG-COMPOSER-MOJIBAKE] Compositeur accentué mal relu par Android

**Piège :** `MediaMetadataRetriever` (et donc le MediaStore) décode mal la trame `TCOM`
accentuée en v2.3 (ISO-8859-1 ou UTF-16) et en v2.4 ISO-8859-1 : « Inès » devient « Inčs ».
Seul v2.4 UTF-8 est correct. Défaut d'Android, pas de jaudiotagger.

**Bonne pratique :** ne pas afficher le compositeur depuis le MediaStore ; le lire avec
jaudiotagger.

- **Origine :** spike GIRA-217, phase 2 (reproductible)
- **Règles liées :** aucune
- **Statut :** actif

### [PIT-TAG-VERSION-NOT-CONVERTED] Changer `iD3V2Version` ne convertit pas un tag existant

**Piège :** `TagOptionSingleton.iD3V2Version` ne s'applique qu'aux tags créés ; un tag
existant garde sa version, sans erreur.

**Bonne pratique :** convertir explicitement (`ID3v24Tag(mp3File.iD3v2Tag)`) quand une
conversion est voulue ; sinon, la politique est de garder la version existante.

- **Origine :** spike GIRA-217, phase 1 (reproductible)
- **Règles liées :** aucune
- **Statut :** actif

### [PIT-TAG-TMP-LOSES-EXTENSION] Fichier temporaire sans extension `.mp3`

**Piège :** jaudiotagger choisit son lecteur d'après l'extension ; une copie temporaire
nommée `x.tmp` n'est pas lue comme un MP3.

**Bonne pratique :** nommer la copie `.<nom>.tmp.mp3`.

- **Origine :** spike GIRA-217, phase 1 (reproductible)
- **Règles liées :** aucune
- **Statut :** actif

### [PIT-TAG-ARTWORK-IMAGEIO-CRASH] Pochette manipulée sans le mode Android

**Piège :** sans `isAndroid = true`, `StandardArtwork` appelle `javax.imageio.ImageIO`,
absent d'Android : plantage à la première pochette.

**Bonne pratique :** activer `isAndroid = true` au démarrage, avant toute manipulation ;
créer les pochettes avec `AndroidArtwork`.

- **Origine :** spike GIRA-217 (reproductible)
- **Règles liées :** aucune
- **Statut :** actif
