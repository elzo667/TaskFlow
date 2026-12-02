# US — Envoyer un résumé des tâches au service de rapports

**Récit utilisateur**
En tant que gestionnaire, je veux un résumé de mes tâches envoyé au service de rapports, afin de produire mes rapports.

**Critères d'acceptation**
- Le résumé indique le nombre de tâches par statut (À faire, Terminée).
- Le résumé indique le nombre de tâches en retard (échéance passée et tâche non terminée).
- L'envoi est simulé : TaskFlow affiche le résumé, l'adresse du service et la clé d'accès masquée (les quatre premiers caractères suivis de `****`).
- Aucun appel réseau n'est effectué.
- Une liste vide produit un résumé à zéro, sans erreur.
- L'adresse et la clé proviennent de la configuration (`rapports.url`, `rapports.cle`), donc de l'environnement courant.
