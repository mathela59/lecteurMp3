# Règle — Isolation & sécurité (confinement SDD)

> Règle de projet chargée au lancement. Complète le filtrage `.claudeignore`.

## Confinement

- Claude Code est lancé **uniquement à la racine Git** du projet.
- Le `.claudeignore` masque builds, logs et specs hors contexte : **ne pas
  contourner** ce filtrage.

## Interdits

- Pas de commandes système arbitraires ou destructrices.
- Pas de modification de fichiers hors du périmètre de la spec en cours.
- Pas de génération de code avant validation de la spec puis du plan par le dev.
- Pas de modification d'une règle métier (feuille `_docs/guidelines/business-rules/<domaine>.md`)
  sans mise à jour de la matrice de traçabilité dans le même commit.
