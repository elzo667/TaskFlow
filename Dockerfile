# Image d'exécution TaskFlow 1.2.0
# Contient seulement le JRE 17 et le JAR shaded produit par ./mvnw clean package
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY target/taskflow-1.2.0-SNAPSHOT.jar /app/taskflow.jar

# Aucune variable secrète ici : la configuration est passée au lancement
# via --env-file ou -e (APP_ENV, TASKFLOW_DONNEES, TASKFLOW_EXPORTS,
# RAPPORTS_URL, RAPPORTS_CLE).

ENTRYPOINT ["java", "-jar", "/app/taskflow.jar"]
