# Intégration continue — pipeline GitHub Actions

## Déclencheurs

Le pipeline `.github/workflows/ci.yml` se lance à chaque pull request et à chaque push sur `main`.

## Jobs et steps

Un seul job `build`, sur `ubuntu-latest` :

1. Récupération du code (`actions/checkout@v4`).
2. Installation de Java 17 (temurin) avec cache Maven (`actions/setup-java@v4`).
3. `./mvnw -B verify` : compilation, tests, rapport JaCoCo. Aucun `-DskipTests`.
4. Lancement du JAR avec le scénario `verification/scenarios/14-resume.txt`, en `APP_ENV=test`, avec `RAPPORTS_CLE` fourni par le secret du dépôt. La sortie est comparée à `verification/references/14-resume-test.txt` avec `diff -u`.
5. `./verification/rejouer.sh` : les 14 scénarios de vérification sont rejoués et comparés à leurs références.
6. Publication en artefacts du JAR shaded et du rapport de couverture `target/site/jacoco/`.

## Secrets

Un seul secret est nécessaire : `RAPPORTS_CLE`. Il est créé dans Settings → Secrets and variables → Actions → New repository secret, et fourni au pipeline via `${{ secrets.RAPPORTS_CLE }}`. Sa valeur n'apparaît jamais dans le fichier, les logs ou la documentation.

## Protection de la branche principale

La branche `main` est protégée :

- une pull request est obligatoire ;
- le job `build` doit réussir avant toute fusion ;
- la règle s'applique aussi au propriétaire du dépôt (`enforce_admins=true`) ;
- aucun commit direct sur `main` après la mise en place de la règle.

La protection se configure avec `gh api` :

    gh api -X PUT repos/:owner/:repo/branches/main/protection \
      -F required_status_checks[strict]=true \
      -F required_status_checks[contexts][]=build \
      -F enforce_admins=true \
      -F required_pull_request_reviews[required_approving_review_count]=0 \
      -F restrictions=null

## Lecture d'un échec

Dans l'onglet Actions, cliquer sur le run en échec, puis sur le job `build`, puis sur le step rouge. Les logs affichent la commande exécutée et l'erreur. En ligne de commande :

    gh run list --limit 5
    gh run view <run-id> --log-failed
