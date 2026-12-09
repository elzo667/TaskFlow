# Image d'exécution TaskFlow 1.2.0
# Contient seulement le JRE 17 et le JAR shaded produit par ./mvnw clean package
FROM eclipse-temurin:17-jre

WORKDIR /app

# Le motif évite d'écrire la version : il trouve taskflow-1.2.0-SNAPSHOT.jar
# comme taskflow-1.2.0.jar. Il ne prend pas original-taskflow-*.jar (le JAR
# sans dépendances laissé par maven-shade-plugin). Lancer ./mvnw clean package
# avant la construction, pour qu'un seul JAR corresponde.
COPY target/taskflow-*.jar /app/taskflow.jar

# Aucune variable secrète ici : la configuration est passée au lancement
# via --env-file ou -e (APP_ENV, TASKFLOW_DONNEES, TASKFLOW_EXPORTS,
# RAPPORTS_URL, RAPPORTS_CLE).

ENTRYPOINT ["java", "-jar", "/app/taskflow.jar"]
