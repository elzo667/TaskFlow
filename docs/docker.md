# Docker — lancer TaskFlow dans un conteneur

## Construire l'image

    ./mvnw clean package
    docker build -t taskflow:1.2.0 .

## Lancer avec un fichier .env

Créer un fichier `.env` à partir de `.env.example` (jamais committé) :

    cp .env.example .env
    # renseigner RAPPORTS_CLE dans .env

Puis :

    docker run -it --rm --env-file .env taskflow:1.2.0

## Conserver les données dans un volume nommé

    docker volume create taskflow-donnees
    docker run -it --rm \
      --env-file .env \
      -e TASKFLOW_DONNEES=/donnees/taches.txt \
      -v taskflow-donnees:/donnees \
      taskflow:1.2.0

Les tâches sont encore là après suppression du conteneur (`--rm`) : le fichier
`taches.txt` est écrit dans le volume `taskflow-donnees`, pas dans le conteneur.

## Récupérer les exports Excel sur le poste

    mkdir -p exports
    docker run -it --rm \
      --env-file .env \
      -e TASKFLOW_EXPORTS=/exports \
      -v "$(pwd -W)/exports:/exports" \
      taskflow:1.2.0

Le classeur exporté dans le conteneur apparaît dans `exports/` sur le poste.
`exports/` est ignoré par Git.

## Sous Windows avec Git Bash

Deux précautions indispensables pour les montages :

    export MSYS_NO_PATHCONV=1          # sinon /donnees devient C:/Program Files/...
    -v "$(pwd -W)/exports:/exports"    # $(pwd -W) donne le chemin Windows du dossier

Sans `MSYS_NO_PATHCONV=1`, Docker Desktop reçoit un chemin MSYS invalide et le
montage échoue. Sans `$(pwd -W)`, le montage pointe vers un chemin Git Bash que
Docker Desktop ne sait pas résoudre.

## Ménage

    docker volume rm taskflow-donnees
    docker rmi taskflow:1.2.0
