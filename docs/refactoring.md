# TaskFlow — Refactoring (mini-projet 2, volet A)

## Filet de sécurité

Un refactoring ne doit changer aucun comportement observable. Pour le prouver, les vérifications du mini-projet 1 ont été transformées en scénarios rejouables ([#58](https://github.com/elzo667/TaskFlow/pull/58), [#59](https://github.com/elzo667/TaskFlow/pull/59)) :

- l'étiquette `v1.0.0` marque le commit remis au mini-projet 1 ;
- `verification/scenarios/` contient 13 fichiers de saisies : ajout, liste, priorité, échéance, statut, sauvegarde, rechargement, tâches à faire et recherche, saisie invalide, et quatre fichiers de données mal formés ;
- `verification/donnees/` fournit l'état de départ de chaque scénario (fichier `taches.txt` copié avant l'exécution, ou aucun fichier) ;
- `verification/references/` contient la sortie produite par la version `v1.0.0`, suivie du contenu de `taches.txt` à la fin du scénario ;
- `verification/rejouer.sh` rejoue tous les scénarios dans un dossier temporaire et compare la sortie à la référence avec `diff`.

Après chaque pas de refactoring, le script doit afficher `13/13 scénarios identiques aux références.` Aucune pull request de refactoring n'a modifié de référence.

Limite connue du filet : l'option 2 avec une liste vide n'est couverte par aucun scénario (seules les options 7 et 8 le sont, dans le scénario 09).

## Diagnostic

Les emplacements sont ceux du tag `v1.0.0` (dossier `taskflow/`).

| Id | Odeur | Emplacement (v1.0.0) | Pourquoi c'est gênant | Refactoring | Issue | PR |
|---|---|---|---|---|---|---|
| R1 | Code dupliqué | `ConsoleTaskFlow` : affichage du tableau dans `afficherTaches`, `afficherTachesAFaire`, `rechercherParTitre` (l. 173-177, 192-196, 220-224) | Changer une colonne oblige à modifier trois endroits | Extract Method `afficherTableau(List<Tache>)`, déplacée ensuite dans `AffichageConsole` | [#45](https://github.com/elzo667/TaskFlow/issues/45) | [#64](https://github.com/elzo667/TaskFlow/pull/64) |
| R2 | Nombres et chaînes magiques | `ConsoleTaskFlow` : format `"%-6s %-55s …"` (l. 173, 175, 192, 194, 220, 222), mot « annuler » (l. 106, 108), choix du menu `"1"` à `"8"` (l. 38-45) ; format de date défini deux fois (`ConsoleTaskFlow` l. 16, `StockageTaches` l. 24) | Largeurs et textes sans nom ; une règle de date peut diverger entre la saisie et le fichier | Constantes nommées pour le format du tableau, le menu et « annuler ». Le format de date est resté défini deux fois (voir « Odeurs restantes ») | [#46](https://github.com/elzo667/TaskFlow/issues/46) | [#61](https://github.com/elzo667/TaskFlow/pull/61) |
| R3 | Méthode trop longue | `ConsoleTaskFlow.ajouterTache` (l. 101-161, trois boucles de saisie) ; `StockageTaches.charger` (l. 45-98) | Difficile à lire et à modifier sans casser une autre partie de la saisie | Extract Method `lireTitre`, `lirePriorite`, `lireEcheance`, `lireTache` | [#47](https://github.com/elzo667/TaskFlow/issues/47) | [#63](https://github.com/elzo667/TaskFlow/pull/63) |
| R4 | Code dupliqué | `ConsoleTaskFlow.terminerTache` (l. 230-236), `modifierPriorite` (l. 247-254), `gererEcheance` (l. 270-277) : lecture de l'identifiant, recherche, message « Aucune tâche ne porte l'identifiant » | La même règle et le même message sont écrits trois fois | Extract Method `demanderTache()` | [#48](https://github.com/elzo667/TaskFlow/issues/48) | [#62](https://github.com/elzo667/TaskFlow/pull/62) |
| R5 | Classe trop chargée, couplage fort | `ConsoleTaskFlow` (335 lignes) : menu, saisies, affichages, chemin du fichier (l. 19), chargement et sauvegarde (l. 56-85) | Ajouter l'export Excel ou le journal oblige à modifier une classe qui fait déjà tout | Extract Class `SaisieConsole` et `AffichageConsole` | [#49](https://github.com/elzo667/TaskFlow/issues/49) | [#64](https://github.com/elzo667/TaskFlow/pull/64) |
| R6 | Nom mystérieux, nombres magiques | `StockageTaches.charger` : tableau `c`, indices `c[0]` à `c[4]`, valeur `5` (l. 58-94) | Une erreur d'indice passe inaperçue à la lecture | Rename `c` → `champs`, constantes pour les indices et le nombre de champs | [#43](https://github.com/elzo667/TaskFlow/issues/43) | [#60](https://github.com/elzo667/TaskFlow/pull/60) |
| R7 | Nom mystérieux, valeurs magiques, code dupliqué, méthode mal placée | `ConsoleTaskFlow` : variable `t` (l. 154, 234, 251, 274, 295, 309) ; choix `"1"`, `"2"`, `"0"` du sous-menu de l'échéance (l. 282-290) ; test « Aucune tâche à afficher » (l. 168-171, 182-185, 201-204) ; détail d'une tâche (l. 156-160) | Un nom d'une lettre oblige à relire le contexte ; le texte et le `case` du sous-menu peuvent diverger ; le message de liste vide est écrit trois fois | Rename, constantes, Extract Method `signalerListeVide()`, Move Method `afficherDetail()` | [#67](https://github.com/elzo667/TaskFlow/issues/67) | [#68](https://github.com/elzo667/TaskFlow/pull/68) |
| R8 | Code dupliqué | `SaisieConsole` (l. 14) et `StockageTaches` (l. 33) : `DateTimeFormatter` `uuuu-MM-dd` strict défini deux fois, utilisé aussi dans `ConsoleTaskFlow` (l. 301) | Modifier le format d'un côté sans l'autre rendrait illisibles des dates acceptées à la saisie | Move Field : `Tache.FORMAT_DATE`, utilisé par les trois classes | [#137](https://github.com/elzo667/TaskFlow/issues/137) | [#138](https://github.com/elzo667/TaskFlow/pull/138) |

Les Issues #43, #46 et #47 indiquaient pour `StockageTaches` des lignes situées au-delà de la fin du fichier (99 lignes au tag `v1.0.0`). Les numéros du tableau ci-dessus ont été vérifiés sur le tag.

Types d'odeurs relevés : code dupliqué, nombres et chaînes magiques, méthode trop longue, classe trop chargée et couplage fort, nom mystérieux, méthode mal placée.

## Avant / après

### R1 — Extract Method : tableau des tâches

Avant (`ConsoleTaskFlow.afficherTaches`, même bloc copié dans deux autres méthodes) :

```java
System.out.printf("%-6s %-55s %-10s %-13s %s%n", "ID", "Titre", "Priorité", "Échéance", "Statut");
for (Tache t : gestion.lister()) {
    System.out.printf("%-6d %-55s %-10s %-13s %s%n", t.getId(), t.getTitre(),
            t.getPriorite().getLibelle(), t.getEcheanceTexte(), t.getStatut().getLibelle());
}
```

Après (`AffichageConsole`, appelée par les trois affichages) :

```java
public void afficherTableau(List<Tache> taches) {
    System.out.printf(FORMAT_ENTETE_TABLEAU, "ID", "Titre", "Priorité", "Échéance", "Statut");
    for (Tache tache : taches) {
        System.out.printf(FORMAT_LIGNE_TABLEAU, tache.getId(), tache.getTitre(),
                tache.getPriorite().getLibelle(), tache.getEcheanceTexte(), tache.getStatut().getLibelle());
    }
}
```

Ce que ça facilite : une colonne ou une largeur se change à un seul endroit, et l'export Excel peut reprendre la même liste de colonnes.

### R4 — Extract Method : retrouver une tâche par son identifiant

Avant (`terminerTache`, même début dans `modifierPriorite` et `gererEcheance`) :

```java
Integer id = lireIdentifiant();
if (id == null) {
    return;
}
Tache t = gestion.trouver(id);
if (t == null) {
    System.out.println("\nAucune tâche ne porte l'identifiant " + id + ".");
}
```

Après :

```java
Tache tache = demanderTache();
if (tache == null) {
    return;
}
```

```java
private Tache demanderTache() {
    Integer id = entree.lireIdentifiant();
    if (id == null) {
        return null;
    }
    Tache tache = gestion.trouver(id);
    if (tache == null) {
        System.out.println("\nAucune tâche ne porte l'identifiant " + id + ".");
        LOG.warn("Identifiant inconnu : {}", id);
    }
    return tache;
}
```

Ce que ça facilite : la journalisation de l'identifiant inconnu (volet C) a été ajoutée à un seul endroit au lieu de trois.

### R6 — Rename et constantes : lecture d'une ligne du fichier

Avant (`StockageTaches.charger`) :

```java
String[] c = ligne.split(SEP, -1);
if (c.length != 5) {
    throw new FormatInvalideException("ligne " + numero + " : 5 champs attendus");
}
...
id = Integer.parseInt(c[0]);
```

Après :

```java
String[] champs = ligne.split(SEP, -1);
if (champs.length != NB_CHAMPS) {
    throw new FormatInvalideException("ligne " + numero + " : 5 champs attendus");
}
...
id = Integer.parseInt(champs[IDX_ID]);
```

Ce que ça facilite : l'ordre des champs du fichier se lit dans les constantes, et ajouter un champ ne demande plus de chercher tous les indices écrits en dur. Le message d'erreur garde le texte « 5 champs attendus » pour ne pas modifier la sortie.

### R7 — Extract Method et Move Method dans ConsoleTaskFlow

Avant (copié dans `afficherTaches`, `afficherTachesAFaire` et `rechercherParTitre`) :

```java
if (gestion.lister().isEmpty()) {
    System.out.println("\nAucune tâche à afficher.");
    return;
}
```

Après :

```java
if (signalerListeVide()) {
    return;
}
```

Avant (fin de `ajouterTache`) :

```java
System.out.println("Identifiant : " + t.getId());
System.out.println("Titre       : " + t.getTitre());
System.out.println("Priorité    : " + t.getPriorite().getLibelle());
System.out.println("Échéance    : " + t.getEcheanceTexte());
System.out.println("Statut      : " + t.getStatut().getLibelle());
```

Après :

```java
affichage.afficherDetail(tache);
```

Ce que ça facilite : `ConsoleTaskFlow` ne fait plus qu'enchaîner les étapes d'une commande ; tout ce qui s'affiche sous forme de tableau ou de fiche est dans `AffichageConsole`. Une nouvelle commande (comme l'export) peut réutiliser `signalerListeVide()`.

### R8 — Move Field : format de date défini une seule fois

Avant (deux définitions identiques, dans `SaisieConsole` et dans `StockageTaches`) :

```java
public static final DateTimeFormatter FORMAT_DATE =
        DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
```

Après (une seule définition, dans `Tache`) :

```java
// Tache.java
public static final DateTimeFormatter FORMAT_DATE =
        DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

// SaisieConsole, StockageTaches, ConsoleTaskFlow
LocalDate.parse(saisie, Tache.FORMAT_DATE);
```

Ce que ça facilite : le format de date de TaskFlow se change à un seul endroit, et la saisie et le fichier de données ne peuvent plus diverger. Vérification : `./mvnw verify` (70 tests, 0 échec) et `./verification/rejouer.sh` (14/14, la base `main` comptant un scénario de plus que `v1.1.0`) après chacun des trois commits.

## Résultat

À la fin du volet A, les responsabilités sont réparties ainsi :

| Classe | Responsabilité |
|---|---|
| `ConsoleTaskFlow` | Menu principal et enchaînement des commandes |
| `SaisieConsole` | Lecture et validation des saisies au clavier |
| `AffichageConsole` | Menu, tableau des tâches, détail d'une tâche |
| `GestionTaches` | Liste des tâches et règles (ajout, statut, priorité, échéance, recherche) |
| `StockageTaches` | Lecture et écriture du fichier `taches.txt` |
| `Tache`, `Priorite`, `Statut` | Modèle de données |

Chaque pull request de refactoring a été suivie d'un `./verification/rejouer.sh` sans aucun écart (13/13). Le refactoring R8, fait à partir de `main`, a été vérifié avec 14/14 scénarios, car `main` compte un scénario de plus (`14-resume`).

## Odeurs restantes

- **Fichier de données dans la console** : `ConsoleTaskFlow` connaît encore le chemin `taches.txt` et affiche les messages de chargement et de sauvegarde. `StockageTaches` ne fait que lire et écrire.
