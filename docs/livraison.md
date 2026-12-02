# Livraison et retour arrière

## Où se trouvent les images

Les images sont publiées dans le GitHub Container Registry :

    ghcr.io/elzo667/taskflow

Chaque publication porte trois étiquettes traçables :

- le numéro de run GitHub Actions (par exemple `13`),
- le SHA du commit (par exemple `492f6fba8486d0801ba8102000ae67c9bffde16d`),
- la version stable `1.2.0`.

L'étiquette `1.2.0` est stable et pointe vers la dernière image de la version 1.2.0.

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
