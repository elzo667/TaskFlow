# Livraison et retour arrière

## Où se trouvent les images

Les images sont publiées dans le GitHub Container Registry :

    ghcr.io/elzo667/taskflow

Chaque publication porte trois étiquettes traçables :

- le numéro de run GitHub Actions (par exemple `13`),
- le SHA du commit (par exemple `492f6fba8486d0801ba8102000ae67c9bffde16d`),
- la version stable `1.2.0`.

L'étiquette `1.2.0` est stable et pointe vers la dernière image de la version 1.2.0.

Depuis #140, l'étiquette de version n'est plus écrite dans le pipeline : le job `publier` la lit dans le nom du JAR testé par le job `build` (`taskflow-<version>.jar`), donc dans le `pom.xml`. Tant que le `pom.xml` est en `1.2.0-SNAPSHOT`, les nouvelles images portent l'étiquette `1.2.0-SNAPSHOT`. L'étiquette `1.2.0` est publiée à nouveau à la fusion du commit qui passe la version à `1.2.0` (#112). Avant cette fusion, l'image `1.2.0` déjà présente dans le registre a été construite à partir de la version `1.2.0-SNAPSHOT`.

## Installer une version publiée

Sur un poste qui n'a que Docker :

    docker pull ghcr.io/elzo667/taskflow:1.2.0
    docker volume create taskflow-donnees
    docker run -it --rm \
      --env-file .env \
      -e TASKFLOW_DONNEES=/donnees/taches.txt \
      -v taskflow-donnees:/donnees \
      ghcr.io/elzo667/taskflow:1.2.0

## Revenir à la version précédente

Pour revenir à une version antérieure, il suffit de changer l'étiquette dans la commande `docker run`. Les données sont conservées dans le volume `taskflow-donnees`, donc elles ne sont pas perdues.

    docker pull ghcr.io/elzo667/taskflow:12
    docker run -it --rm \
      --env-file .env \
      -e TASKFLOW_DONNEES=/donnees/taches.txt \
      -v taskflow-donnees:/donnees \
      ghcr.io/elzo667/taskflow:12

Aucune recompilation n'est nécessaire : on change simplement l'étiquette de l'image.
