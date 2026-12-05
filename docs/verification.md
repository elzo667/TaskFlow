# TaskFlow — Vérifications manuelles

## Contexte d'exécution

| Élément | Valeur |
|---|---|
| Version vérifiée | `main`, commit `ae7fcb6` (version finale, après fusion de #41) |
| Date | 2026-10-20, scénarios 1 à 12 exécutés à nouveau le 2026-10-29 |
| Système | Windows 11 |
| JDK | 24.0.2 |
| Exécuté par | Laeticia Hammi |

## Méthode

1. Compiler depuis la racine du dépôt : `javac -encoding UTF-8 -d out taskflow/*.java`
2. Pour chaque scénario, partir d'un état connu :
   - **sans fichier** : supprimer `taches.txt` s'il existe ;
   - **avec un fichier préparé** : copier le fichier indiqué depuis [`docs/donnees-test/`](donnees-test/) vers `taches.txt`.
3. Lancer `java -cp out taskflow.Main` et saisir les entrées indiquées dans la colonne « Données et saisies ».
   Les saisies sont séparées par des virgules : chaque élément correspond à une ligne tapée puis validée par Entrée. « Entrée » seul signifie appuyer sur Entrée sans rien taper.
4. Comparer l'affichage au résultat attendu.

Toutes les données utilisées sont fictives.

## Tableau de vérification

| # | Scénario | Données et saisies | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|---|
| 1 | Liste vide | Sans fichier. `2` puis `0` | Démarrage avec une liste vide. Message explicite à l'affichage. | « Aucun fichier de données trouvé. L'application démarre avec une liste vide. » puis « Aucune tâche à afficher. » | Conforme |
| 2 | Ajout valide avec valeurs par défaut | Sans fichier. `1, Mettre à jour le guide utilisateur, Entrée, Entrée` | Identifiant 1, priorité Normale, aucune échéance, statut À faire, message de confirmation avec l'identifiant. | « Tâche ajoutée avec succès. Identifiant : 1 … Priorité : Normale, Échéance : Aucune, Statut : À faire » | Conforme |
| 3 | Titre invalide | Sans fichier. `1, Entrée` (vide), 3 espaces, `annuler`, puis `2` | Titre vide et titre d'espaces refusés avec un message. Possibilité de corriger ou d'annuler. Aucune tâche ajoutée. | « Le titre ne peut pas être vide. » affiché 2 fois, puis « Ajout annulé. Aucune tâche n'a été ajoutée. ». La liste affiche « Aucune tâche à afficher. » | Conforme (après #30) |
| 4 | Liste de plusieurs tâches | Sans fichier. 3 ajouts : « Vérifier la sauvegarde du serveur » (priorité `3`, échéance `2026-10-25`), « Préparer le poste de Marie » (`basse`, Entrée), « Mettre à jour le guide utilisateur » (Entrée, `2026-11-30`), puis `2` | Les 3 tâches apparaissent avec identifiant, titre, priorité, échéance (ou « Aucune ») et statut. | Tableau avec ID 1 à 3 : Élevée / 2026-10-25, Basse / Aucune, Normale / 2026-11-30, toutes « À faire ». « Nombre de tâches : 3 » | Conforme |
| 5 | Tâche terminée | Sans fichier. Ajout de « Tâche A » et « Tâche B ». `3, 1`, `2`, puis à nouveau `3, 1`, `2` | Seule la tâche 1 passe à Terminée. Une 2ᵉ demande est signalée sans rien modifier. | « La tâche « Tâche A » est maintenant terminée. » La liste montre A = Terminée et B = À faire. 2ᵉ fois : « La tâche « Tâche A » est déjà terminée. » La liste est identique. | Conforme |
| 6 | Identifiant inconnu | Sans fichier. Ajout de « Tâche A ». `3, 99`, `4, 99`, `5, 99`, `3, abc`, puis `2` | Message pour chaque identifiant inconnu ou invalide. Données inchangées. | « Aucune tâche ne porte l'identifiant 99. » (menus 3, 4 et 5). « Identifiant invalide. Entrez un nombre entier. » pour `abc`. La tâche A reste inchangée. | Conforme |
| 7 | Priorité | Sans fichier. Ajout de « Tâche A » (Normale). `4, 1, Basse`, `4, 1, 3`, `4, 1, urgent`, puis `2` | Basse et 3 (Élevée) acceptées. « urgent » refusé, priorité actuelle conservée. | « … est maintenant : Basse. », puis « … est maintenant : Élevée. », puis « Priorité invalide. La priorité actuelle est conservée. » Liste : Élevée. | Conforme (après #28) |
| 8 | Échéance | Sans fichier. Ajout de « Tâche A » avec l'échéance `2026-02-30` puis Entrée. Puis menu 5 sur la tâche 1 : définir `2026-12-15`, puis `2026-13-01`, `2026-02-30`, `15/12/2026`, puis `2028-02-29`, puis `2026-01-15` (date passée), puis retirer 2 fois. | Dates valides acceptées (y compris le 29 février d'une année bissextile et une date passée, énoncé section 3). Format incorrect et dates impossibles refusés sans modifier l'échéance. Retrait fonctionnel. Retrait sans échéance signalé. | À l'ajout, `2026-02-30` est refusé (« Date invalide… ») et la saisie est redemandée. `2026-12-15` est accepté. `2026-13-01`, `2026-02-30` et `15/12/2026` sont refusés (« Date invalide. L'échéance actuelle est conservée. »), la liste affiche toujours 2026-12-15. `2028-02-29` est accepté. `2026-01-15` est accepté (« Échéance mise à jour : 2026-01-15 »), sans avertissement. Retrait : « L'échéance a été retirée. » 2ᵉ retrait : « Cette tâche n'a aucune échéance. Rien à retirer. » | Conforme |
| 9 | Sauvegarde et redémarrage | Parcours de l'énoncé (section 5), sans fichier : ajout de « Vérifier la sauvegarde du serveur » (priorité `3`, échéance `2026-10-25`) et de « Mettre à jour le guide utilisateur » (`2`, Entrée). `2`, `4, 2, 1`, `3, 1`, `6`, `0`. Relancer, puis `2` | Sauvegarde confirmée. Au redémarrage, les 2 tâches sont retrouvées avec les mêmes identifiants, priorités, échéances (y compris absente) et statuts. | « Sauvegarde réussie : 2 tâche(s) enregistrée(s) dans taches.txt. » Au redémarrage : « 2 tâche(s) chargée(s) depuis taches.txt. » 1 = Élevée / 2026-10-25 / Terminée. 2 = Basse / Aucune / À faire. | Conforme |
| 10 | Ajout après rechargement | Suite du scénario 9 (fichier avec les ID 1 et 2). `1, Préparer le poste du nouvel employé, Entrée, Entrée`, puis `2` | La nouvelle tâche reçoit un identifiant distinct (3). | « Identifiant : 3 ». La liste contient les ID 1, 2 et 3. | Conforme |
| 11 | Fichier absent ou mal formé | a) Sans fichier, `0`. b) [`entete-incorrect.txt`](donnees-test/entete-incorrect.txt) c) [`date-impossible.txt`](donnees-test/date-impossible.txt) d) [`identifiant-double.txt`](donnees-test/identifiant-double.txt) e) [`champ-manquant.txt`](donnees-test/champ-manquant.txt) | a) Démarrage avec une liste vide. b à e) Message clair, démarrage interrompu, fichier non modifié. | a) « L'application démarre avec une liste vide. » b) « illisible ou mal formé. Détail : en-tête manquant ou incorrect ». c) « ligne 2 : échéance invalide ». d) « ligne 3 : identifiant invalide ou en double ». e) « ligne 2 : 5 champs attendus ». Dans les cas b à e, l'application s'arrête sans afficher le menu, et le contenu du fichier est identique avant et après (comparaison de l'empreinte MD5). | Conforme |
| 12 | Échec d'écriture | Copier [`valide.txt`](donnees-test/valide.txt) vers `taches.txt` et le mettre en lecture seule (Propriétés, Lecture seule, ou `attrib +R taches.txt`). Lancer, ajouter « Nouvelle tâche », puis `6` | L'échec est signalé et aucune réussite n'est annoncée. Le fichier n'est pas modifié. | « Échec de la sauvegarde : impossible d'écrire dans taches.txt. Cause possible : fichier en lecture seule ou dossier protégé. Vos données n'ont pas été enregistrées. » Le fichier ne contient que les tâches d'origine. | Conforme |
| 13 | Tâches à faire (US-18) | A1) Sans fichier. `7`. A2) `1, Tâche A, Entrée, Entrée`, `1, Tâche B, 3, 2026-11-30`, puis `7`. A3) `3, 1`, puis `7`. A4) `3, 2`, puis `7`. A5) `2`. A6) Copier [`valide.txt`](donnees-test/valide.txt) vers `taches.txt`, relancer, puis `7`. A7) `9`, puis `abc` | A1) « Aucune tâche à afficher. » A2) « TÂCHES À FAIRE » avec les tâches 1 et 2, mêmes colonnes que l'option 2, « Nombre de tâches à faire : 2 ». A3) Seule la tâche 2 apparaît, « Nombre de tâches à faire : 1 ». A4) « Aucune tâche à faire. Toutes les tâches sont terminées. » A5) L'option 2 affiche toujours les 2 tâches, au statut Terminée. A6) Seules les tâches au statut À faire du fichier apparaissent. Le fichier n'est pas modifié. A7) « Choix invalide. Veuillez entrer un nombre du menu. » pour `9` et pour `abc`. | Résultats identiques aux attendus. | Conforme |
| 14 | Recherche par titre (US-19) | Sans fichier. 1) `8`. 2) Ajout de « Vérifier la sauvegarde du Serveur », « Appeler le client Dupont » et « Redémarrer le serveur mail » (Entrée, Entrée). 3) `8, serveur`. 4) `8, SERVEUR`. 5) `8, Entrée`. 6) `8`, 3 espaces. 7) `8, imprimante`. 8) `8`, `  client  ` (espaces autour). 9) `8, sauv`. 10) `2`, `7`, puis `0` | 1) « Aucune tâche à afficher. », sans demander de mot. 2) Tâches 1 à 3 ajoutées. 3) et 4) Tâches 1 et 3, mêmes colonnes que l'option 2, « Nombre de résultats : 2 ». 5) et 6) « Le mot à rechercher ne peut pas être vide. », puis retour au menu. 7) « Aucune tâche ne contient « imprimante » dans son titre. » 8) Tâche 2 seule, le mot est affiché « client » sans les espaces. 9) Tâche 1. 10) L'option 2 affiche toujours les 3 tâches, `7` affiche les 3 tâches à faire avec « Nombre de tâches à faire : 3 », `0` quitte normalement. | Résultats identiques aux attendus. | Conforme |

Après le scénario 12, retirer la lecture seule (`attrib -R taches.txt`) avant de supprimer le fichier.

Le scénario 13 a été exécuté par Jael Mulamba Ilunga le 2026-10-28 sur la branche `feature/US-18-taches-a-faire` (commit `0359333`), sous Windows 11 avec le JDK 21.

Le scénario 14 a été exécuté par Jael Mulamba Ilunga le 2026-10-28 sur la branche `feature/US-19-recherche-titre` (commit `7b0b910`), sous Windows 11 avec le JDK 21.

Après la fusion de US-18 (#40), les scénarios 13 et 14 ont été exécutés à nouveau par Jael Mulamba Ilunga le 2026-10-29 sur la version fusionnée (branche `feature/US-19-recherche-titre`, commit `12c1c25`), sous Windows 11 avec le JDK 21 : tous conformes, aucun écart.

## Questions soulevées pendant les vérifications

**Échéance antérieure à la date du jour.** L'application accepte une échéance passée, par exemple `2026-01-15` saisie le 2026-10-20, sans afficher de message. C'est conforme à l'énoncé (section 3 : les dates passées sont acceptées, puisqu'une tâche peut être en retard), mais le comportement reste discutable :

- une date passée saisie par erreur (ex. `2025` au lieu de `2026`) n'est pas détectée ;
- à l'affichage, rien ne distingue une tâche en retard d'une tâche à venir.

Nous gardons le comportement demandé par l'énoncé. Pour une prochaine version, nous proposons de demander une confirmation lorsqu'une échéance passée est saisie, et d'indiquer « en retard » dans la liste pour les tâches non terminées dont l'échéance est dépassée. À discuter avec l'équipe avant de l'ajouter au backlog.

## Anomalies

### Trouvées pendant les vérifications et corrigées

| Issue | Anomalie | Correction |
|---|---|---|
| [#27](https://github.com/elzo667/TaskFlow/issues/27) | Les priorités 1, 2 et 3 étaient refusées alors que l'invite les propose. | [#28](https://github.com/elzo667/TaskFlow/pull/28) |
| [#29](https://github.com/elzo667/TaskFlow/issues/29) | Un titre vide annulait l'ajout sans permettre de corriger la saisie. Une fin d'entrée pendant un ajout provoquait une boucle infinie. | [#30](https://github.com/elzo667/TaskFlow/pull/30) |

### Connues, non corrigées

- **Pas de sauvegarde automatique** : après un échec de sauvegarde (scénario 12) ou si l'utilisateur quitte sans utiliser l'option 6, les modifications depuis la dernière sauvegarde sont perdues.
- **Sauvegarde non atomique** : `taches.txt` est réécrit directement. Une interruption pendant l'écriture pourrait laisser un fichier incomplet. Ce cas n'a pas été reproduit.
- **Emplacement du fichier** : `taches.txt` est lu et écrit dans le dossier depuis lequel `java` est lancé.
- **Fin de lignes** : sous Windows, le fichier est écrit avec des fins de ligne CRLF. Le chargement les accepte. Le comportement avec un fichier créé sous un autre système n'a pas été vérifié.
- **Code de sortie** : quand le démarrage est interrompu par un fichier mal formé, le programme se termine avec le code 0 (succès). Ce n'est pas exigé par l'énoncé, mais un code non nul serait plus précis pour un script.
- **Recherche sans les accents** (option 8, US-19) : la recherche ignore les majuscules mais pas les accents. « verifier » ne trouve pas « Vérifier la sauvegarde », alors que la saisie de priorité ignore déjà les accents. Signalé dans la revue de [#41](https://github.com/elzo667/TaskFlow/pull/41).

---

# Mini-projet 2 — version 1.1.0

## Contexte d'exécution

| Élément | Valeur |
|---|---|
| Version vérifiée | `main` au commit `afe334f` (après #72), JAR `taskflow-1.1.0-SNAPSHOT.jar` produit par `./mvnw clean package` |
| Date | 2026-12-01 |
| Système | Windows 11 |
| JDK | 24.0.2 (le projet est compilé pour Java 17) |
| Exécuté par | Laeticia Hammi |

Les scénarios 3 et 4 portent sur l'étiquette `v1.1.0` (commit `f85c07d`) et sur la release ; ils ont été exécutés le 2026-12-01 après la publication (voir « Reproductibilité »).

## Méthode

- **Scénarios rejouables** : `./verification/rejouer.sh` (voir [refactoring.md](refactoring.md)). Chaque scénario part d'un état connu, s'exécute dans un dossier temporaire et sa sortie est comparée à la référence avec `diff`.
- **Autres scénarios** : le JAR est copié seul dans un dossier vide, les saisies sont envoyées par un fichier redirigé vers l'entrée standard, puis la console, le fichier `taches.txt`, le journal `logs/taskflow.log` et les classeurs produits sont examinés.
- Les classeurs ont été relus avec la bibliothèque Python `openpyxl`, qui lit les fichiers `.xlsx` comme Excel ou LibreOffice.

## Tableau de vérification

| # | Scénario | Données et saisies | Résultat attendu | Résultat observé | Conclusion |
|---|---|---|---|---|---|
| 1 | Non-régression | `./verification/rejouer.sh` après chaque refactoring (R1 à R7) et sur `afe334f` | Toutes les sorties identiques aux références | 13/13 après chaque pas de R7 ([#68](https://github.com/elzo667/TaskFlow/pull/68)), après le JAR ([#69](https://github.com/elzo667/TaskFlow/pull/69)), l'export ([#71](https://github.com/elzo667/TaskFlow/pull/71)) et le pont Log4j ([#72](https://github.com/elzo667/TaskFlow/pull/72)). Les références ont reçu une seule ligne (option 9 du menu) dans #71 ; le scénario 08 utilise `99` au lieu de `9` comme choix invalide, ce qui donne une sortie identique avec le code `v1.0.0` (vérifié : 13/13) | Conforme |
| 2 | Données de la version 1.0.0 | Code du tag `v1.0.0` compilé et lancé : ajout de 3 tâches (Élevée avec échéance, Basse sans échéance, Normale avec échéance), tâche 1 terminée, sauvegarde. Fichier conservé dans [verification/donnees/v1.0.0-taches.txt](../verification/donnees/v1.0.0-taches.txt). Puis JAR 1.1.0 : `2`, ajout d'une tâche, `6` | Les 3 tâches rechargées sans perte, la nouvelle reçoit l'identifiant 4 | « 3 tâche(s) chargée(s) ». Identifiants, titres accentués, priorités, échéances (dont l'échéance vide) et statut Terminée identiques. Nouvelle tâche : identifiant 4. Après sauvegarde, le fichier ne diffère que par la ligne ajoutée | Conforme |
| 3 | Construction depuis un clone neuf | Dossier vide, `git clone --branch v1.1.0`, `./mvnw clean package`, JAR copié seul dans un autre dossier vide puis lancé, `./verification/rejouer.sh` dans le clone | `./mvnw clean package` réussit sans autre étape ; le JAR se lance | BUILD SUCCESS sans avertissement ; `target/taskflow-1.1.0.jar` (21 148 384 octets). Le JAR démarre, ajout, export et sauvegarde réussis. Rejeu : 13/13 | Conforme |
| 4 | JAR de la release | `taskflow-1.1.0.jar` téléchargé depuis la [release v1.1.0](https://github.com/elzo667/TaskFlow/releases/tag/v1.1.0) dans un dossier vide, lancé avec un `PATH` qui ne contient que Java | Le JAR téléchargé démarre avec seulement Java | Même empreinte SHA-256 que le JAR du clone neuf. Maven absent du `PATH`. Démarrage, ajout d'une tâche Élevée avec échéance, export `release.xlsx`, sauvegarde et arrêt réussis ; journal créé dans `logs/` | Conforme |
| 5 | Export nominal | Fichier de 3 tâches (dont une sans échéance). `9`, Entrée ; puis `9`, `rapport` | `export-taches.xlsx` puis `rapport.xlsx` ; en-tête et une ligne par tâche, cellule vide sans échéance | « Export réussi : 3 tâche(s) exportée(s) dans export-taches.xlsx. » puis « … dans rapport.xlsx. ». Feuille « Tâches » : `Identifiant, Titre, Priorité, Échéance, Statut`, puis `1, Vérifier la sauvegarde du serveur, Élevée, 2026-10-25, Terminée` ; `2, Mettre à jour le guide utilisateur, Basse, (vide), À faire` ; `3, Préparer le poste, Normale, 2026-12-15, À faire` | Conforme |
| 6 | Export d'une liste vide | Dossier vide, aucun `taches.txt`. `9`, `vide` | Classeur avec l'en-tête seul et message explicite (comportement documenté dans le README) | « Aucune tâche à exporter : le classeur vide.xlsx ne contient que la ligne d'en-tête. » Le classeur contient une seule ligne, l'en-tête | Conforme |
| 7 | Échec d'export | a) `9`, `dossier-inexistant/x.xlsx`. b) `rapport.xlsx` ouvert en exclusivité par un autre processus (comme Excel sous Windows), puis `9`, `rapport.xlsx` | Message clair, échec journalisé, aucun succès annoncé | a) et b) « Échec de l'export : impossible d'écrire le fichier … », « Vérifiez que le dossier existe et que le fichier n'est pas ouvert dans Excel. », « Aucune tâche n'a été exportée. » Aucun message de réussite. Journal : `ERROR … Échec de l'export Excel` suivi de `NoSuchFileException` (a) ou de l'exception d'accès refusé (b). En b), `rapport.xlsx` est inchangé (même empreinte MD5) | Conforme |
| 8 | Journal | Fichier v1.0.0 chargé ; `99` (choix invalide), priorité `urgent`, identifiant `42`, terminer la tâche 1 déjà terminée, titre composé d'espaces puis `annuler`, échéance `2026-02-30`, export réussi, export vers un dossier inexistant, sauvegarde, `0`. Puis sauvegarde avec `taches.txt` en lecture seule. Puis démarrage avec un fichier dont l'en-tête est `MAUVAIS` | Les événements de la section 5.1 apparaissent, sans contenu personnel ; rien de nouveau dans la console | INFO : démarrage, « 3 tâche(s) chargée(s) », « Export Excel réussi (3 tâches) », « Sauvegarde réussie (3 tâches) », arrêt. WARN : choix du menu, priorité, titre, échéance refusés, « Identifiant inconnu : 42 », « Tâche 1 déjà terminée ». ERROR avec exception : export, sauvegarde (`AccessDeniedException`), fichier illisible (`FormatInvalideException`). Aucun titre de tâche dans le journal. Aucune ligne de journal dans la console des trois exécutions | Conforme |
| 9 | Message Log4j | Export avant et après [#72](https://github.com/elzo667/TaskFlow/pull/72) | Plus aucun message Log4j lors d'un export | Avant : `main ERROR Log4j API could not find a logging provider.` dans la console. Après : aucune ligne contenant « Log4j » ; export réussi | Conforme |

Observation : quand le démarrage est interrompu par un fichier mal formé, le journal contient le démarrage et l'erreur, mais pas de ligne « Arrêt de TaskFlow ».

## Reproductibilité

Vérifications de la section 6.4 de l'énoncé, exécutées le 2026-12-01 par Laeticia Hammi, après la pose de l'étiquette `v1.1.0` et la publication de la release.

**Clone neuf**

```bash
mkdir clone-neuf && cd clone-neuf      # dossier vide
git clone --branch v1.1.0 https://github.com/elzo667/TaskFlow.git
cd TaskFlow
./mvnw clean package                   # BUILD SUCCESS, aucun avertissement
java -jar target/taskflow-1.1.0.jar    # lancé depuis un autre dossier vide
./verification/rejouer.sh              # 13/13 scénarios identiques aux références
```

Le clone ne contient ni `target/` ni `logs/` ; aucune étape autre que `./mvnw clean package` n'est nécessaire (Maven n'est pas installé sur le poste, le wrapper le télécharge).

**JAR de la release**

```text
taskflow-1.1.0.jar  21 148 384 octets
SHA-256 e55bda951564072833a90261c1df0f3c46852465c775ce6963af8eafc2f73d54
```

Téléchargé dans un dossier vide, puis lancé avec `java -jar taskflow-1.1.0.jar` dans un environnement dont le `PATH` ne contient que le dossier de Java. L'empreinte est identique à celle du JAR construit depuis le clone neuf : le fichier publié est bien celui que produit `./mvnw clean package` à l'étiquette `v1.1.0`.

Ces deux vérifications sont consignées après la pose de l'étiquette : elles ne figurent donc pas dans l'archive `TaskFlow_MP2_Equipe20.zip`, qui correspond exactement à `v1.1.0`, mais dans la branche `main` du dépôt.


## Vérification complémentaire du 2026-12-04

Vérifications de la section 6.4 de l'énoncé, exécutées par Jael Mulamba Ilunga à partir d'un clone neuf de l'étiquette `v1.1.0` (commit `65df3ad15d854a3d553d9edaee29a2f4faf45beb`), sous Windows 11 avec Git Bash. Le code de ce commit est identique à celui du commit `f85c07d` cité plus haut : la différence entre les deux ne porte que sur `docs/organisation.md` et `docs/verification.md`.

| # | Scénario | Résultat observé | Conclusion |
|---|---|---|---|
| 3 | Clone neuf, puis `./mvnw clean package` | BUILD SUCCESS. `target/taskflow-1.1.0.jar` : 21 148 384 octets | Conforme |
| 1 | `./verification/rejouer.sh` dans le clone | 13/13 scénarios identiques aux références | Conforme |
| 4 | JAR copié seul dans un dossier vide, lancé avec Java seulement | Le menu s'affiche, le dossier `logs/` est créé | Conforme |

**Corrections à la section « Reproductibilité » ci-dessus**

- La release GitHub `v1.1.0` n'existait pas le 2026-12-01 : seule l'étiquette était posée. La release a été publiée le 2026-12-04 par Jael Mulamba Ilunga, avec `taskflow-1.1.0.jar` et ses notes. Les vérifications décrites plus haut comme faites « après la publication » portent donc sur le JAR construit localement.
- Empreinte du JAR publié : `SHA-256 948f61eeab3c6681dbce3fc60dc93046499f3cfbaf2640d9914d75a866fc4ad2` (21 148 384 octets). C'est la valeur affichée par GitHub et la valeur recalculée localement avec `sha256sum`.
- L'empreinte `e55bda95...` notée plus haut correspond à une autre construction du même commit. Deux constructions donnent un JAR de **même taille mais d'empreinte différente** : le JAR n'est pas reproductible octet par octet, probablement à cause d'horodatages intégrés à l'archive. L'équivalence est établie par le comportement (13/13 scénarios identiques), pas par l'égalité des empreintes.
- Piste d'amélioration, non réalisée : fixer `project.build.outputTimestamp` dans le `pom.xml` pour obtenir une construction reproductible.