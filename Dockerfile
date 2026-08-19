# --- Étape 1 : build (compile le jar + le bundle frontend Vaadin en mode production) ---
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
# Télécharge les dépendances en cache avant de copier le code, pour accélérer les rebuilds.
RUN mvn -B dependency:go-offline || true
COPY src ./src
COPY frontend ./frontend
RUN mvn -B clean package -Pproduction -DskipTests

# --- Étape 2 : image d'exécution, légère, sans Maven/JDK complet ---
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /app/target/sangconnect-1.0.0.jar app.jar

# Render fournit la variable PORT à l'exécution - server.port=${PORT:8081} dans
# application.properties s'y adapte automatiquement, rien à faire ici.
ENTRYPOINT ["java", "-jar", "app.jar"]
