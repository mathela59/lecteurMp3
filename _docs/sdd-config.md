# Configuration SDD du projet

> Métadonnées de projet pour la méthodologie SDD. **Fichier versionné** (committé,
> jamais gitignoré) afin que toute l'équipe — et toute exécution ultérieure des
> commandes `sdd-*` — partage les mêmes réglages **sans qu'on repose les mêmes
> questions**.
>
> Renseigné par le **formulaire de `/clara-app-ai-dev-plugin:sdd-init`** (ou, à
> défaut, par la première commande qui en a besoin). Une fois une valeur fixée —
> y compris « aucun » ou « à définir plus tard » — la question n'est **plus jamais
> reposée** : les exécutions suivantes lisent ces valeurs.

## Source de tickets

- **Type** : `autre`
- **Clé projet JIRA** : `sans objet`
- **Projet gitlab** : `sans objet`
- **Host GitLab** : `git@github.com:mathela59/lecteurMp3.git`
- **Note (autre)** : `gira` (tickets locaux, cf. `.gira-path` et skill `gira:*`)

> **Résolution de la source** par les commandes du cycle (`sdd-next`, `sdd-spec`…) :
> - `jira` → skill [[jira-integration]] (MCP Atlassian) ; clé projet ci-dessus.
> - `onegit` → skill [[gitlab-integration]] (API REST GitLab + jeton de
>   `~/.git-credentials`) ; projet + host ci-dessus. Clé de ticket au format `#N`
>   (réf. complète `groupe/projet#N`).
> - `autre` / `à définir plus tard` → pas de source automatique : les commandes le
>   signalent et invitent à compléter ce fichier (ou à travailler sans ticket, cf.
>   `/clara-app-ai-dev-plugin:sdd-reverse-eng` pour un code sans gestionnaire de tickets).

## Page projet (documentation)

- **Type** : `à définir plus tard`
- **Référence** : `à définir plus tard`

> Destination de l'export des règles métier et de la matrice de traçabilité
> (Étape 7, `/clara-app-ai-dev-plugin:sdd-export-confluence`). Pour l'instant
> l'export automatisé cible **Confluence** ; `onegit-wiki` / `autre` sont
> **stockés** ici mais l'export dédié est *à suivre* (publication manuelle en
> attendant).

## Exécution des outils

- **Mode** : `hote`
- **Préfixe d'exécution** : `sans objet`

> **Comment lancer les tests et les outils qualité de ce projet.** Les dépendances
> vivent souvent dans un conteneur (ni `php`, ni `composer`, ni `node_modules` sur le
> poste) : sans ce réglage, les commandes s'exécutent sur l'hôte et rendent « N/A »
> ou un échec trompeur — la vérification annonce alors qu'elle ne vérifie rien.
>
> Le **préfixe** est ce qui est placé devant chaque commande. Exemples :
> `docker compose exec -T php`, `make exec --`, ou rien du tout pour l'hôte.
> Lu par `scripts/sdd-quality.sh`, utilisé aux étapes 3 (`sdd-implement`, portée
> étape) et 4 (`sdd-verify`, portée ticket).

## Provenance

- **Initialisé avec le plugin** : `0.16.2`
- **Date d'initialisation** : `2026-12-06`
- **Schéma `_docs/`** : `v5`
- **Dernière mise à jour (`sdd-update`)** : `jamais`

> **Version plugin = instantané au scaffold** (non mis à jour ensuite). Le plugin
> évolue (mise à jour continue par la place de marché) : ce champ ne reflète **pas** la
> version installée, mais celle qui a **généré** cette arborescence — utile au diagnostic.
>
> **Schéma `_docs/` = pilote des migrations.** C'est la version de **structure** du
> dossier (découplée du SemVer plugin). `/clara-app-ai-dev-plugin:sdd-update` le compare
> au schéma cible du plugin et applique les migrations manquantes, puis met à jour ces
> champs. Renseignés par `/clara-app-ai-dev-plugin:sdd-init` (init) et `:sdd-update` (maj).
