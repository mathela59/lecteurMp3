# Domaines du projet

> **Liste canonique des domaines fonctionnels.** Source de vérité pour les
> préfixes de règles métier `[BR-<DOMAINE>-…]` et pour le découpage par domaine
> des guidelines (`guidelines/technical-rules/<domaine>.md`,
> `guidelines/business-rules/<domaine>.md`, `guidelines/common-pitfalls/<domaine>.md`).
>
> Tout nouveau domaine est déclaré **ici en premier**, avant de créer ses fichiers
> de règles.

| Domaine | Préfixe `[BR-…]` | Description | Epics gira | Règles métier | Règles techniques | Règles front | Pièges courants |
|---------|------------------|-------------|------------|---------------|-------------------|--------------|-----------------|
| Bibliothèque | `BR-LIB` | Indexation des MP3 locaux (MediaStore → Room), parcours par artiste / album / dossier. Inclut la classification musique / livre audio et les pochettes. Modules `core/data`, `feature/library` | GIRA-2 | `../guidelines/business-rules/lib.md` | `../guidelines/technical-rules/lib.md` | `../guidelines/frontend-rules/lib.md` | `../guidelines/common-pitfalls/lib.md` |
| Lecture | `BR-PLAY` | Service Media3, file de lecture, arrière-plan, notification, égaliseur, Android Auto, widget. Modules `core/player`, `feature/player` | GIRA-3, GIRA-7 (égaliseur), GIRA-8 (Android Auto), GIRA-9 (widget) | `../guidelines/business-rules/play.md` | `../guidelines/technical-rules/play.md` | `../guidelines/frontend-rules/play.md` | `../guidelines/common-pitfalls/play.md` |
| Livres audio | `BR-BOOK` | Reprise de position, chapitres, vitesse, sauts, minuteur de sommeil, signets. Module `feature/audiobooks` | GIRA-4 | `../guidelines/business-rules/book.md` | `../guidelines/technical-rules/book.md` | `../guidelines/frontend-rules/book.md` | `../guidelines/common-pitfalls/book.md` |
| Playlists | `BR-PLAYLIST` | Création et gestion des playlists. Playlists automatiques, import/export M3U. Module `feature/playlists` | GIRA-5 | `../guidelines/business-rules/playlist.md` | `../guidelines/technical-rules/playlist.md` | `../guidelines/frontend-rules/playlist.md` | `../guidelines/common-pitfalls/playlist.md` |
| Recherche | `BR-SEARCH` | Recherche plein texte (Room FTS). Inclut la recherche vocale (Assistant, Android Auto). Module `feature/search` | GIRA-6 | `../guidelines/business-rules/search.md` | `../guidelines/technical-rules/search.md` | `../guidelines/frontend-rules/search.md` | `../guidelines/common-pitfalls/search.md` |
| Réglages | `BR-SETTINGS` | Préférences utilisateur (DataStore). Module `feature/settings` | réparti (GIRA-52, GIRA-56…) | `../guidelines/business-rules/settings.md` | `../guidelines/technical-rules/settings.md` | `../guidelines/frontend-rules/settings.md` | `../guidelines/common-pitfalls/settings.md` |
| Tags ID3 | `BR-TAG` | Lecture et édition des tags ID3 (jaudiotagger). Module `core/data` | GIRA-10 | `../guidelines/business-rules/tag.md` | [`../guidelines/technical-rules/tag.md`](../guidelines/technical-rules/tag.md) | `../guidelines/frontend-rules/tag.md` | [`../guidelines/common-pitfalls/tag.md`](../guidelines/common-pitfalls/tag.md) |

> **Découpage aligné sur le backlog gira (2026-12-06)** et sur les modules Gradle
> (`settings.gradle.kts`). Pas encore de code métier (les modules `core/*` et `feature/*`
> sont vides). L'égaliseur, Android Auto et le widget sont rattachés à `PLAY` car ils
> pilotent le même service de lecture ; ils pourront devenir des domaines à part s'ils
> portent assez de règles. Le socle (GIRA-1) et le design (GIRA-11) ne sont pas des domaines.
> Seuls les fichiers liés (`tag.md`) existent ; les autres seront créés au premier
> ticket qui touche le domaine.

> **Domaine `UI` (facultatif).** Le **socle** d'interface partagé (tokens, composants,
> a11y) vit dans [`design-system.md`](design-system.md), pas dans un domaine. Mais une
> règle **graphique de nature métier** (branding imposé, niveau WCAG contractuel,
> responsive minimal opposable) se déclare comme un domaine `UI` portant des
> `[BR-UI-…]`, au même titre que les autres `[BR-…]`. La colonne « Règles front »
> ci-dessus ne crée un fichier `frontend-rules/<domaine>.md` que pour les domaines à
> incidence UI.

## Conventions

- **Nom de domaine** : court, en MAJUSCULES pour le préfixe (`AUTH`, `PAY`), en
  minuscules pour le nom de fichier (`auth.md`, `pay.md`).
- **Unicité** : un domaine = un préfixe = un fichier métier + un fichier technique.
- Découpage **par domaine d'emblée**, même avec peu de domaines (cohérence et
  passage à l'échelle sans réorganisation ultérieure).
