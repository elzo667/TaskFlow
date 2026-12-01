# TaskFlow — Construction avec Maven (mini-projet 2, volets B, C et D)

## Construire et lancer

Il n'est pas nécessaire d'installer Maven : le Maven Wrapper (`mvnw`, `mvnw.cmd`, `.mvn/wrapper/`) télécharge Maven 3.9.9 au premier lancement.

```bash
./mvnw clean package
java -jar target/taskflow-1.1.0.jar
```

Sous Windows (invite de commandes) : `mvnw.cmd clean package`.

Prérequis : un JDK 17 ou plus récent. `./mvnw clean package` depuis un clone neuf ne demande aucune autre étape.

## Structure du projet

```text
pom.xml                         description du projet pour Maven
mvnw, mvnw.cmd, .mvn/wrapper/   Maven Wrapper (versionnés, mvnw exécutable)
src/main/java/taskflow/         sources Java
src/main/resources/logback.xml  configuration du journal (copiée dans le JAR)
verification/                   scénarios rejouables, références v1.0.0, données de départ
docs/                           documentation
target/                         produit par le build, ignoré par Git
logs/                           journal produit à l'exécution, ignoré par Git
```

Les sources ont été déplacées de `taskflow/` vers `src/main/java/taskflow/` avec `git mv` ([#65](https://github.com/elzo667/TaskFlow/pull/65)), ce qui conserve leur historique (`git log --follow`). Le paquetage `taskflow` correspond au dossier `src/main/java/taskflow/`.

## Rôle de chaque partie du pom.xml

| Partie | Valeur | Rôle |
|---|---|---|
| `groupId` | `ca.inf1763.equipe20` | Identifie l'organisation (ici l'équipe 20 du cours) |
| `artifactId` | `taskflow` | Nom de l'artefact ; il donne le nom du JAR |
| `version` | `1.1.0-SNAPSHOT` pendant le développement, `1.1.0` à la livraison | `SNAPSHOT` signale une version en cours, qui peut encore changer |
| `maven.compiler.release` | `17` | Compile pour Java 17 et vérifie que seules les API de Java 17 sont utilisées. Même version que dans le README |
| `project.build.sourceEncoding` | `UTF-8` | Encodage des sources (accents dans les messages) |
| `dependencies` | logback-classic, poi-ooxml, log4j-to-slf4j | Bibliothèques nécessaires, chacune avec une version explicite |
| `maven-compiler-plugin` | 3.13.0 | Phase `compile` : compile `src/main/java` vers `target/classes` |
| `maven-jar-plugin` | 3.4.2 | Phase `package` : crée le JAR de nos seules classes |
| `maven-shade-plugin` | 3.6.2 | Phase `package`, juste après : crée le JAR exécutable avec toutes les dépendances (voir plus bas) |

Les deux premiers plugins sont ceux que Maven utilise de toute façon ; les déclarer fixe leur version, ce qui rend le build identique d'un poste à l'autre.

## Dépendances

### Arbre des dépendances

Sortie de `./mvnw dependency:tree` :

```text
ca.inf1763.equipe20:taskflow:jar:1.1.0-SNAPSHOT
+- ch.qos.logback:logback-classic:jar:1.6.8:compile
|  +- ch.qos.logback:logback-core:jar:1.6.8:compile
|  \- org.slf4j:slf4j-api:jar:2.0.19:compile
+- org.apache.poi:poi-ooxml:jar:6.0.0:compile
|  +- org.apache.poi:poi:jar:6.0.0:compile
|  |  +- commons-codec:commons-codec:jar:1.23.0:compile
|  |  +- org.apache.commons:commons-math3:jar:3.6.1:compile
|  |  \- com.zaxxer:SparseBitSet:jar:1.3:compile
|  +- org.apache.poi:poi-ooxml-lite:jar:6.0.0:compile
|  +- org.apache.xmlbeans:xmlbeans:jar:5.4.1:compile
|  +- org.apache.commons:commons-compress:jar:1.28.0:compile
|  |  \- org.apache.commons:commons-lang3:jar:3.18.0:compile
|  +- commons-io:commons-io:jar:2.22.0:compile
|  +- com.github.virtuald:curvesapi:jar:1.08:compile
|  +- org.apache.logging.log4j:log4j-api:jar:2.26.1:compile
|  \- org.apache.commons:commons-collections4:jar:4.6.0:compile
\- org.apache.logging.log4j:log4j-to-slf4j:jar:2.26.1:runtime
```

### Lecture de l'arbre

- **Dépendances directes** (premier niveau, déclarées dans le `pom.xml`) : `logback-classic`, `poi-ooxml` et `log4j-to-slf4j`.
- **Dépendances transitives** (niveaux suivants) : les 14 autres. Maven les ajoute parce que nos dépendances directes en ont besoin. Nous n'en avons déclaré aucune.
- **Pourquoi `slf4j-api` apparaît sans être déclaré** : notre code utilise `org.slf4j.Logger` et `LoggerFactory`, mais c'est `logback-classic` qui déclare `slf4j-api` comme dépendance, car Logback est une implémentation de cette API. En ajoutant Logback, on reçoit l'API avec la bonne version.
- `log4j-to-slf4j` dépend aussi de `log4j-api` et de `slf4j-api`. L'arbre ne les répète pas sous ce nœud : Maven ne garde qu'une copie de chaque bibliothèque, celle déjà retenue plus haut.

### Portées

- `compile` (par défaut) : nécessaire pour compiler et pour exécuter. C'est le cas de SLF4J, Logback et POI, que notre code appelle directement.
- `runtime` : nécessaire seulement à l'exécution. `log4j-to-slf4j` n'est jamais appelé par notre code ; il sert à POI pendant l'exécution, d'où cette portée. Les deux portées sont incluses dans le JAR livré.

### Effet sur la taille du JAR livré

| JAR | Taille |
|---|---|
| `original-taskflow-1.1.0.jar` (nos classes seulement) | 25 Ko |
| `taskflow-1.1.0.jar` (avec toutes les dépendances) | environ 21 Mo |

Taille des dépendances incluses : environ 20,5 Mo, dont 13 Mo pour POI (`poi-ooxml-lite` 5,9 Mo, `poi` 3,0 Mo, `poi-ooxml` 2,0 Mo), 2,2 Mo pour `xmlbeans` et 2,2 Mo pour `commons-math3`. La journalisation (SLF4J, Logback, pont Log4j) représente environ 1,3 Mo. Avant l'ajout de POI, le JAR exécutable faisait environ 1 Mo.

L'export Excel multiplie donc la taille du JAR par 20 environ. C'est acceptable pour un outil installé sur quelques postes ; `poi-ooxml-lite` est déjà la variante réduite des schémas Office.

### Choix des versions

Chaque dépendance et chaque plugin a une version fixe. Les trois bibliothèques sont à la dernière version stable publiée sur Maven Central (vérifié le 2026-12-01) ; aucune version n'est en `SNAPSHOT` ni en préversion.

| Bibliothèque | Version | Justification |
|---|---|---|
| `logback-classic` | 1.6.8 | Dernière version stable de la branche 1.x. Elle s'appuie sur `slf4j-api` 2.0.x. |
| `poi-ooxml` | 6.0.0 | Dernière version stable. Nouvelle version majeure (5 → 6) : selon la gestion sémantique de version, elle peut contenir des changements incompatibles. Nous n'utilisons que l'API de base (`XSSFWorkbook`, `Sheet`, `Row`, `Cell`), inchangée. Ses classes sont compilées pour Java 17, le minimum du projet. |
| `log4j-to-slf4j` | 2.26.1 | Même version que le `log4j-api` tiré par POI, pour que le pont corresponde à l'API. Les versions 3.0.0 publiées sont des `alpha` et des `beta`, donc écartées. |
| `maven-shade-plugin` | 3.6.2 | Dernière version stable. |
| `maven-compiler-plugin`, `maven-jar-plugin` | 3.13.0, 3.4.2 | Versions stables fixées lors du passage à Maven ([#65](https://github.com/elzo667/TaskFlow/pull/65)). Des versions plus récentes existent (3.16.0 et 3.5.1) ; ce sont des changements mineurs, compatibles selon la gestion sémantique de version. Les versions 4.0.0 publiées sont des `beta`, donc à écarter. |

Gestion sémantique de version (`MAJEUR.MINEUR.CORRECTIF`) : un changement de correctif corrige des anomalies sans changer l'API, un changement mineur ajoute des fonctions compatibles, un changement majeur peut casser la compatibilité. Une version suivie de `-alpha`, `-beta` ou `-RC` est une préversion, non stable.

## Artefact exécutable

Le plugin `maven-shade-plugin` 3.6.2 est lié à la phase `package` ([#69](https://github.com/elzo667/TaskFlow/pull/69)). La commande `./mvnw clean package` enchaîne ces phases du cycle de vie :

1. `clean` : supprime `target/` ;
2. `validate`, `compile` : compile les sources (`maven-compiler-plugin`) ;
3. `process-resources` : copie `logback.xml` dans `target/classes` ;
4. `test` : aucun test pour l'instant (mini-projet 3) ;
5. `package` : `maven-jar-plugin` crée le JAR de nos classes, puis `maven-shade-plugin` le remplace par un JAR qui contient aussi toutes les dépendances. Le JAR d'origine est gardé sous le nom `original-taskflow-….jar`.

Configuration du plugin :

- `ManifestResourceTransformer` écrit `Main-Class: taskflow.Main` dans le manifeste, ce qui permet `java -jar` ;
- `ServicesResourceTransformer` fusionne les fichiers `META-INF/services` des dépendances. C'est par ce mécanisme que SLF4J trouve Logback et que l'API Log4j trouve le pont vers SLF4J ;
- `ApacheLicenseResourceTransformer` et `ApacheNoticeResourceTransformer` regroupent les fichiers de licence des bibliothèques Apache ;
- les manifestes d'origine, les `module-info.class`, `META-INF/DEPENDENCIES` et les signatures sont exclus : ils sont propres à chaque JAR d'origine, et une signature n'est plus valide une fois les classes regroupées ;
- `createDependencyReducedPom` est à `false`, pour ne pas créer de fichier `dependency-reduced-pom.xml` à la racine du dépôt.

Le build ne produit aucun avertissement.

## Journal

`src/main/resources/logback.xml` envoie le journal dans `logs/taskflow.log` (dossier courant), avec la date, le niveau, la classe et le message. Aucun appender ne vise la console : les messages destinés à l'utilisateur ne changent pas, ce que confirment les scénarios rejouables.

## Problème Log4j et solution retenue

**Constat.** Après l'ajout de POI ([#71](https://github.com/elzo667/TaskFlow/pull/71)), chaque export affichait dans la console :

```text
2026-12-01T20:25:44.756548800Z main ERROR Log4j API could not find a logging provider.
```

**Cause.** POI ne journalise pas avec SLF4J mais avec l'API Log4j 2 (`log4j-api`, dépendance transitive de `poi-ooxml`). Une API de journalisation n'écrit rien elle-même : elle cherche une implémentation au démarrage. Le projet n'en contenait aucune pour Log4j, donc l'API affichait ce message d'erreur sur la console.

**Solution.** Les entreprises font passer tous les journaux d'une application par une seule implémentation, à l'aide de ponts (« bridges ») : chaque API secondaire est redirigée vers l'API principale. Nous avons ajouté `org.apache.logging.log4j:log4j-to-slf4j` ([#72](https://github.com/elzo667/TaskFlow/pull/72)). Ce pont implémente l'API Log4j en transmettant chaque message à SLF4J, donc à Logback :

```text
POI ──> API Log4j ──> log4j-to-slf4j ──> API SLF4J ──> Logback ──> logs/taskflow.log
TaskFlow ─────────────────────────────> API SLF4J ──┘
```

Résultat : plus aucun message Log4j dans la console, et les éventuels messages de POI arrivent dans le même fichier de journal que les nôtres, avec la même configuration.

Il ne faut pas ajouter en plus `log4j-slf4j2-impl` (le pont inverse, de SLF4J vers Log4j) : les deux ponts ensemble renverraient les messages en boucle.
