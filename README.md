# TaskFlow

Application Java en ligne de commande pour gérer une liste de tâches : ajout, affichage, priorité, échéance, statut, sauvegarde et rechargement, export Excel, journal, et résumé envoyé au service de rapports.

Projet réalisé dans le cadre du cours INF1763 — Mini-projet 1 (version 1.0.0), mini-projet 2 (version 1.1.0) et mini-projet 3 (version 1.2.0).

**Version actuelle : 1.2.0.** Elle ajoute des tests automatisés, une configuration par environnement, une image Docker et un pipeline GitHub Actions qui teste chaque changement et publie l'image.

**Documentation complète** : [docs/Documentation_TaskFlow.docx](docs/Documentation_TaskFlow.docx) (document Word : installation, architecture, tests, configuration, Docker, intégration continue, livraison et retour arrière, contribution).

**Installer la version 1.2.0 avec Docker** : image `ghcr.io/elzo667/taskflow:1.2.0`, voir [docs/livraison.md](docs/livraison.md). La version précédente reste disponible : [release v1.1.0](https://github.com/elzo667/TaskFlow/releases/tag/v1.1.0) (fichier `taskflow-1.1.0.jar`).

## Équipe

| Membre | GitHub |
|---|---|
| Elhadji N Diagne | [@elzo667](https://github.com/elzo667) |
| Laeticia Hammi | [@Laeticiahammi](https://github.com/Laeticiahammi) |
| Jael Mulamba Ilunga | [@JJael](https://github.com/JJael) | 

L'organisation de l'équipe, le backlog, la définition de terminé et les itérations sont décrits dans [docs/organisation.md](docs/organisation.md).
Les vérifications manuelles sont consignées dans [docs/verification.md](docs/verification.md).
La façon de contribuer (Issues, branches, commits, pull requests, conditions de fusion) est décrite dans [CONTRIBUTING.md](CONTRIBUTING.md).
Le suivi du travail se fait dans le tableau GitHub Projects [TaskFlow - Suivi MP1](https://github.com/users/JJael/projects/1) (accès réservé à l'équipe et à l'enseignant).

## Fonctionnalités

1. **Ajouter une tâche** : titre obligatoire, priorité (Normale par défaut), échéance facultative au format `AAAA-MM-JJ`. L'identifiant et le statut « À faire » sont attribués automatiquement.
2. **Afficher les tâches** : identifiant, titre, priorité, échéance (ou « Aucune ») et statut. Message explicite si la liste est vide.
3. **Marquer une tâche comme terminée** : signale un identifiant inconnu ou une tâche déjà terminée.
4. **Modifier la priorité** : Basse, Normale ou Élevée (saisie par le mot ou par le numéro 1, 2, 3). Une valeur invalide laisse la priorité inchangée.
5. **Gérer l'échéance** : définir, modifier ou retirer. Une date au mauvais format ou impossible (ex. `2026-02-30`) est refusée.
6. **Sauvegarder** les données dans un fichier local. Elles sont rechargées automatiquement au démarrage suivant.
7. **Afficher seulement les tâches à faire** : mêmes colonnes que l'option 2, avec le nombre de tâches à faire. Message explicite si la liste est vide ou si toutes les tâches sont terminées.
8. **Rechercher une tâche par un mot du titre** : sans tenir compte des majuscules, mêmes colonnes que l'option 2, avec le nombre de résultats. Un mot vide est refusé. Message explicite si la liste est vide ou si aucune tâche ne correspond.
9. **Exporter les tâches vers Excel** : crée un classeur `.xlsx` avec une ligne d'en-tête puis une ligne par tâche (voir « Export Excel »).
10. **Envoyer le résumé au service de rapports** : nombre total de tâches, nombre de tâches à faire, terminées et en retard (échéance passée et tâche non terminée). L'envoi est simulé : TaskFlow affiche le résumé, l'adresse du service et la clé d'accès masquée (quatre premiers caractères suivis de `****`). Aucun appel réseau n'est fait.
0. **Quitter** l'application.

## Prérequis

- **JDK 17 ou plus récent** (`javac` et `java` accessibles dans le terminal). Le pipeline et l'image Docker utilisent Java 17 (Eclipse Temurin).
- **Maven n'est pas à installer** : le Maven Wrapper (`mvnw`, `mvnw.cmd`) télécharge la bonne version au premier lancement.
- **Docker Desktop**, seulement pour lancer TaskFlow dans un conteneur (voir « Docker »).
- **Git Bash** sous Windows : les commandes de ce fichier sont écrites pour Git Bash.

Vérifier l'installation :

```bash
java -version
javac -version
docker --version
```

## Compiler et exécuter

Depuis la racine du dépôt (le dossier qui contient `README.md` et `pom.xml`), dans Git Bash :

```bash
./mvnw clean package
export RAPPORTS_CLE=<valeur de test>
java -jar target/taskflow-1.2.0.jar
```

Pendant le développement, la version est `1.2.0-SNAPSHOT` et le JAR s'appelle `taskflow-1.2.0-SNAPSHOT.jar`. Sous Windows (invite de commandes) : `mvnw.cmd clean package`.

TaskFlow refuse de démarrer si la clé du service de rapports manque. Il affiche alors :

```text
Configuration invalide : La clé rapports.cle est absente ou vide. Définissez la variable d'environnement RAPPORTS_CLE.
```

La valeur de test de la clé est transmise à part à l'équipe et à l'enseignant ; elle n'est pas écrite dans la documentation.

`./mvnw clean package` lance aussi les tests, puis produit dans `target/` (ignoré par Git) un JAR exécutable qui contient toutes les dépendances (SLF4J, Logback, Apache POI). Voir [docs/build.md](docs/build.md).

Sous Windows, si les accents s'affichent mal dans la console, exécuter `chcp 65001` avant de lancer l'application.

## Configuration

Le même JAR fonctionne dans tous les environnements : on ne recompile jamais pour changer d'environnement. L'environnement est choisi par la variable `APP_ENV` : `dev` (par défaut), `test` ou `prod`.

| Clé | Variable d'environnement | Valeur par défaut | Rôle |
|---|---|---|---|
| `taskflow.donnees` | `TASKFLOW_DONNEES` | `taches.txt` | Fichier de données |
| `taskflow.exports` | `TASKFLOW_EXPORTS` | `exports` | Dossier des classeurs Excel |
| `rapports.url` | `RAPPORTS_URL` | dépend de l'environnement | Adresse du service de rapports |
| `rapports.cle` | `RAPPORTS_CLE` | aucune (secret, obligatoire) | Clé d'accès au service de rapports |

Les valeurs sont lues dans cet ordre, la plus forte en premier :

1. paramètre `-D` sur la ligne de commande (exemple : `java -Drapports.url=http://... -jar ...`) ;
2. variable d'environnement ;
3. fichier de l'environnement, `src/main/resources/application-<env>.properties` ;
4. fichier de base, `src/main/resources/application.properties`.

Un environnement inconnu arrête TaskFlow au démarrage avec le message `Environnement inconnu : <valeur>. Définissez APP_ENV parmi dev, test, prod.`

Le fichier `.env.example` liste les variables attendues, sans valeur secrète. Pour créer son propre `.env` (ignoré par Git) et le charger dans Git Bash :

```bash
cp .env.example .env
# ouvrir .env et renseigner RAPPORTS_CLE
set -a; source .env; set +a
java -jar target/taskflow-1.2.0.jar
```

`java -jar` ne lit pas le fichier `.env` tout seul : il faut le charger dans le terminal comme ci-dessus, ou le passer à Docker avec `--env-file`. La ligne `RAPPORTS_URL` de `.env.example` remplace l'adresse du fichier de l'environnement : pour utiliser l'adresse de `test` ou de `prod`, mettre cette ligne en commentaire dans `.env`.

## Docker

Depuis la racine du dépôt, dans Git Bash :

```bash
./mvnw clean package
docker build -t taskflow:1.2.0 .
docker run -it --rm --env-file .env taskflow:1.2.0
```

Avec Docker Compose (volume nommé pour les données, dossier `exports/` monté sur le poste) :

```bash
docker compose run --rm taskflow
docker compose down -v
```

Sous Windows avec Git Bash, exécuter `export MSYS_NO_PATHCONV=1` avant les commandes `docker run` qui montent un dossier, et écrire le chemin du dossier avec `$(pwd -W)`. Le détail (volume des données, récupération des exports, ménage) est dans [docs/docker.md](docs/docker.md).

## Tests et couverture

```bash
./mvnw verify
```

Cette commande compile, lance les tests JUnit (`src/test/java`) et produit le rapport de couverture JaCoCo dans `target/site/jacoco/index.html`, à ouvrir dans un navigateur. Le 2026-12-09, sur `main`, 70 tests réussissent, répartis dans 7 classes de test.

## Intégration continue et livraison

Le pipeline `.github/workflows/ci.yml` se lance à chaque pull request et à chaque push sur `main` :

- le job `build` compile, lance les tests, rejoue les scénarios de vérification et publie le JAR et le rapport de couverture en artefacts ;
- sur `main` seulement, et seulement si `build` a réussi, le job `publier` construit l'image Docker à partir du JAR testé et la publie dans GitHub Container Registry (`ghcr.io/elzo667/taskflow`), avec le numéro du run, l'identifiant du commit et la version comme étiquettes.

La branche `main` est protégée : une pull request et la réussite du job `build` sont obligatoires avant toute fusion. Voir [docs/ci.md](docs/ci.md) pour le pipeline et [docs/livraison.md](docs/livraison.md) pour installer une version publiée et revenir à la précédente.

## Exemple d'utilisation

```text
TASKFLOW — Gestion des tâches

Aucun fichier de données trouvé.
L'application démarre avec une liste vide.

1. Ajouter une tâche
2. Afficher les tâches
3. Marquer une tâche comme terminée
4. Modifier la priorité d'une tâche
5. Gérer l'échéance d'une tâche
6. Sauvegarder les données
7. Afficher seulement les tâches à faire
8. Rechercher une tâche par un mot du titre
9. Exporter les tâches vers Excel
10. Envoyer le résumé au service de rapports
0. Quitter

Votre choix : 1

AJOUTER UNE TÂCHE

Titre : Vérifier la sauvegarde du serveur

Priorité : Basse (1), Normale (2) ou Élevée (3)
Appuyez sur Entrée pour choisir Normale.
Votre priorité : 3

Échéance au format AAAA-MM-JJ
Appuyez sur Entrée pour ne pas préciser d'échéance.
Votre échéance : 2026-11-03

Tâche ajoutée avec succès.

Identifiant : 1
Titre       : Vérifier la sauvegarde du serveur
Priorité    : Élevée
Échéance    : 2026-11-03
Statut      : À faire

Votre choix : 2

LISTE DES TÂCHES

ID     Titre                                                   Priorité   Échéance      Statut
1      Vérifier la sauvegarde du serveur                       Élevée     2026-11-03    À faire

Nombre de tâches : 1

Votre choix : 6

Sauvegarde réussie : 1 tâche(s) enregistrée(s) dans taches.txt.

Votre choix : 0

Fermeture de TaskFlow. À bientôt.
```

## Fichier de données

### Emplacement

Par défaut, le fichier s'appelle **`taches.txt`**. Il est créé **dans le dossier courant**, c'est-à-dire le dossier depuis lequel la commande `java` est lancée (normalement la racine du dépôt). Il est ignoré par Git (`.gitignore`). Un autre chemin peut être choisi avec la variable `TASKFLOW_DONNEES` (voir « Configuration ») ; dans Docker, c'est ce qui permet d'écrire le fichier dans un volume.

### Format

Fichier texte encodé en UTF-8 :

- **Ligne 1** : l'en-tête `TASKFLOW-V1`.
- **Lignes suivantes** : une tâche par ligne, 5 champs séparés par une **tabulation** :

| Champ | Valeurs possibles |
|---|---|
| Identifiant | entier positif, unique |
| Titre | texte non vide |
| Priorité | `BASSE`, `NORMALE` ou `ELEVEE` |
| Échéance | date `AAAA-MM-JJ`, ou **vide** si aucune échéance |
| Statut | `A_FAIRE` ou `TERMINEE` |

Exemple (`→` représente une tabulation) :

```text
TASKFLOW-V1
1→Vérifier la sauvegarde du serveur→ELEVEE→2026-11-03→TERMINEE
2→Mettre à jour le guide utilisateur→BASSE→→A_FAIRE
```

Compatibilité : les versions 1.1.0 et 1.2.0 utilisent le même format. Un fichier sauvegardé par la version 1.0.0 est rechargé sans perte (exemple : [verification/donnees/v1.0.0-taches.txt](verification/donnees/v1.0.0-taches.txt)).

## Export Excel

Option **9** du menu, avec la bibliothèque Apache POI.

- **Nom du fichier** : saisi par l'utilisateur. Avec Entrée seule, le fichier s'appelle `export-taches.xlsx`. L'extension `.xlsx` est ajoutée si elle manque.
- **Emplacement** : dans le dossier des exports, `exports/` par défaut (relatif au dossier courant, ignoré par Git). Le dossier est créé s'il n'existe pas. Un autre dossier peut être choisi avec la variable `TASKFLOW_EXPORTS`.
- **Contenu** : une feuille « Tâches », une ligne d'en-tête (Identifiant, Titre, Priorité, Échéance, Statut), puis une ligne par tâche. Une tâche sans échéance laisse la cellule Échéance vide. L'échéance est écrite sous forme de texte `AAAA-MM-JJ`.
- **Liste vide** : le classeur est créé avec la ligne d'en-tête seulement, et un message l'indique.
- **Échec** (dossier impossible à créer, fichier ouvert dans Excel sous Windows) : un message l'explique, aucun succès n'est annoncé, l'erreur est écrite dans le journal et un fichier existant n'est pas modifié.
- Les fichiers `.xlsx` sont ignorés par Git.

## Journal

TaskFlow tient un journal dans **`logs/taskflow.log`** (dossier `logs` créé dans le dossier courant), avec SLF4J et Logback. Une ligne par événement : date et heure, niveau, classe, message. Exemple :

```text
2026-12-01 15:36:22 INFO  taskflow.StockageTaches - 3 tâche(s) chargée(s)
2026-12-01 15:36:22 WARN  taskflow.ConsoleTaskFlow - Identifiant inconnu : 42
```

- **INFO** : démarrage et arrêt, nombre de tâches chargées, sauvegarde réussie, export réussi.
- **WARN** : saisie invalide refusée, identifiant inconnu, tâche déjà terminée.
- **ERROR** : fichier de données illisible ou mal formé, échec d'une sauvegarde ou d'un export, avec l'exception.

Le journal ne s'affiche pas dans la console. Il contient les identifiants des tâches, jamais leur titre. Le fichier grandit à chaque lancement ; il peut être supprimé sans risque. Le dossier `logs/` est ignoré par Git.

## Sauvegarde et rechargement

- **Sauvegarde** : uniquement sur demande, avec l'option **6** du menu. Le fichier est entièrement réécrit avec toutes les tâches. Si l'écriture échoue (fichier en lecture seule, dossier protégé), un message d'échec s'affiche et aucune réussite n'est annoncée.
- **Rechargement** : automatique au démarrage.
  - Fichier absent : l'application démarre avec une liste vide.
  - Fichier présent et valide : les tâches sont rechargées avec leurs identifiants, priorités, échéances et statuts. La prochaine tâche reçoit l'identifiant le plus grand + 1.
  - Fichier illisible ou mal formé (en-tête incorrect, champ manquant, identifiant en double, date ou valeur invalide) : un message indique le problème et la ligne concernée, puis l'application s'arrête **sans modifier le fichier**.
- **Quitter sans sauvegarder** (option 0) : les modifications depuis la dernière sauvegarde sont perdues.

## Limites et anomalies connues

- Pas de sauvegarde automatique : il faut utiliser l'option 6 avant de quitter.
- Avec la valeur par défaut, le fichier `taches.txt` dépend du dossier depuis lequel l'application est lancée : la lancer depuis un autre dossier fait démarrer avec une autre liste. `TASKFLOW_DONNEES` permet de fixer un chemin.
- L'envoi du résumé (option 10) est simulé : aucun rapport n'arrive réellement au service de rapports.
- `java -jar` ne lit pas le fichier `.env` : les variables doivent être chargées dans le terminal (voir « Configuration »).
- La sauvegarde réécrit directement `taches.txt` : si l'écriture est interrompue en cours de route, le fichier peut être incomplet.
- Une tabulation dans un titre est remplacée par une espace (la tabulation sert de séparateur dans le fichier).
- Il n'est pas possible de supprimer une tâche ni de modifier son titre (hors du périmètre du mini-projet 1).
- La recherche par titre (option 8) ignore les majuscules mais pas les accents : « verifier » ne trouve pas « Vérifier ».
- L'export écrit l'échéance sous forme de texte : Excel ne la reconnaît pas comme une date pour les tris ou les filtres par date.
- Le journal `logs/taskflow.log` n'est jamais vidé ni découpé automatiquement.
- Le JAR exécutable pèse environ 21 Mo, dont 13 Mo pour Apache POI (voir [docs/build.md](docs/build.md)).
- Les anomalies relevées pendant les vérifications sont suivies dans les [Issues](https://github.com/elzo667/TaskFlow/issues) et dans [docs/verification.md](docs/verification.md).

## Vérification

Les scénarios de `verification/scenarios/` rejouent des saisies clavier et comparent la sortie aux références de la v1.0.0 (`verification/references/`). Depuis l'ajout de l'export ([#71](https://github.com/elzo667/TaskFlow/pull/71)), les références contiennent en plus la ligne `9. Exporter les tâches vers Excel` du menu, et depuis la version 1.2.0 la ligne `10. Envoyer le résumé au service de rapports`. Le scénario 14 vérifie le résumé. Chaque scénario part d'un état connu : fichier absent, ou copie d'un fichier de `verification/donnees/`.

    ./mvnw clean package
    ./verification/rejouer.sh

Le script utilise le JAR de `target/`. Pour rejouer une autre version, définir `TASKFLOW_CMD` (voir l'en-tête du script).

Résultat attendu : `14/14 scénarios identiques aux références.`, aucune ligne `FAIL`. Le pipeline lance ce script à chaque pull request.
