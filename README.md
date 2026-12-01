# TaskFlow

Application Java en ligne de commande pour gérer une liste de tâches : ajout, affichage, priorité, échéance, statut, sauvegarde et rechargement, export Excel et journal.

Projet réalisé dans le cadre du cours INF1763 — Mini-projet 1 (version 1.0.0) et mini-projet 2 (version 1.1.0).

**Télécharger la version 1.1.0** : [release v1.1.0](https://github.com/elzo667/TaskFlow/releases/tag/v1.1.0) (fichier `taskflow-1.1.0.jar`, à lancer avec `java -jar taskflow-1.1.0.jar`).

## Équipe

| Membre | GitHub |
|---|---|
| Elhadji N Diagne | [@elzo667](https://github.com/elzo667) |
| Laeticia Hammi | [@Laeticiahammi](https://github.com/Laeticiahammi) |
| Jael Mulamba Ilunga | [@JJael](https://github.com/JJael) | 

L'organisation de l'équipe, le backlog, la définition de terminé et les itérations sont décrits dans [docs/organisation.md](docs/organisation.md).
Les vérifications manuelles sont consignées dans [docs/verification.md](docs/verification.md).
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
0. **Quitter** l'application.

## Prérequis

- **JDK 17 ou plus récent** (`javac` et `java` accessibles dans le terminal). Le projet a été testé avec le **JDK 17** (Eclipse Temurin).
- **Maven n'est pas à installer** : le Maven Wrapper (`mvnw`, `mvnw.cmd`) télécharge la bonne version au premier lancement.
- Pour seulement utiliser TaskFlow, Java suffit : le JAR de la release contient toutes ses bibliothèques (SLF4J, Logback, Apache POI). Voir [docs/build.md](docs/build.md).

Vérifier l'installation :

```bash
java -version
javac -version
```

## Compiler et exécuter

Depuis la racine du dépôt (le dossier qui contient `README.md` et `pom.xml`) :

```bash
./mvnw clean package
java -jar target/taskflow-1.1.0.jar
```

Sous Windows (invite de commandes) : `mvnw.cmd clean package`. Pendant le développement, le JAR s'appelle `taskflow-1.1.0-SNAPSHOT.jar`.

`./mvnw clean package` produit dans `target/` (ignoré par Git) un JAR exécutable qui contient toutes les dépendances. Pour installer TaskFlow sur un poste qui n'a que Java, il suffit de copier ce fichier, ou celui de la [release](https://github.com/elzo667/TaskFlow/releases/tag/v1.1.0), et de lancer `java -jar taskflow-1.1.0.jar`.

Sous Windows, si les accents s'affichent mal dans la console, exécuter `chcp 65001` avant de lancer l'application.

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

Le fichier s'appelle **`taches.txt`**. Il est créé **dans le dossier courant**, c'est-à-dire le dossier depuis lequel la commande `java` est lancée (normalement la racine du dépôt). Il est ignoré par Git (`.gitignore`).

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

Compatibilité : la version 1.1.0 utilise le même format. Un fichier sauvegardé par la version 1.0.0 est rechargé sans perte (exemple : [verification/donnees/v1.0.0-taches.txt](verification/donnees/v1.0.0-taches.txt)).

## Export Excel

Option **9** du menu, avec la bibliothèque Apache POI.

- **Nom du fichier** : saisi par l'utilisateur. Avec Entrée seule, le fichier s'appelle `export-taches.xlsx`. L'extension `.xlsx` est ajoutée si elle manque.
- **Emplacement** : relatif au dossier courant (le même que `taches.txt`), sauf si l'utilisateur saisit un chemin.
- **Contenu** : une feuille « Tâches », une ligne d'en-tête (Identifiant, Titre, Priorité, Échéance, Statut), puis une ligne par tâche. Une tâche sans échéance laisse la cellule Échéance vide. L'échéance est écrite sous forme de texte `AAAA-MM-JJ`.
- **Liste vide** : le classeur est créé avec la ligne d'en-tête seulement, et un message l'indique.
- **Échec** (dossier inexistant, fichier ouvert dans Excel sous Windows) : un message l'explique, aucun succès n'est annoncé, l'erreur est écrite dans le journal et un fichier existant n'est pas modifié.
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
- Le fichier `taches.txt` dépend du dossier depuis lequel l'application est lancée : la lancer depuis un autre dossier fait démarrer avec une autre liste.
- La sauvegarde réécrit directement `taches.txt` : si l'écriture est interrompue en cours de route, le fichier peut être incomplet.
- Une tabulation dans un titre est remplacée par une espace (la tabulation sert de séparateur dans le fichier).
- Il n'est pas possible de supprimer une tâche ni de modifier son titre (hors du périmètre du mini-projet 1).
- La recherche par titre (option 8) ignore les majuscules mais pas les accents : « verifier » ne trouve pas « Vérifier ».
- L'export écrit l'échéance sous forme de texte : Excel ne la reconnaît pas comme une date pour les tris ou les filtres par date.
- Le journal `logs/taskflow.log` n'est jamais vidé ni découpé automatiquement.
- Le JAR exécutable pèse environ 21 Mo, dont 13 Mo pour Apache POI (voir [docs/build.md](docs/build.md)).
- Les anomalies relevées pendant les vérifications sont suivies dans les [Issues](https://github.com/elzo667/TaskFlow/issues) et dans [docs/verification.md](docs/verification.md).

## Vérification

Les scénarios de `verification/scenarios/` rejouent des saisies clavier et comparent la sortie aux références de la v1.0.0 (`verification/references/`). Depuis l'ajout de l'export ([#71](https://github.com/elzo667/TaskFlow/pull/71)), les références contiennent en plus la ligne `9. Exporter les tâches vers Excel` du menu ; rien d'autre n'a changé. Chaque scénario part d'un état connu : fichier absent, ou copie d'un fichier de `verification/donnees/`.

    ./mvnw clean package
    ./verification/rejouer.sh

Le script utilise le JAR de `target/`. Pour rejouer une autre version, définir `TASKFLOW_CMD` (voir l'en-tête du script).

Résultat attendu : `13/13 scénarios identiques aux références`, aucune ligne `FAIL`. À utiliser après chaque refactoring.
