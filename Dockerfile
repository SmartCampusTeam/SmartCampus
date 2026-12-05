<<<<<<< HEAD
# Étape 1 : Construction (Build)
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests

# Étape 2 : Exécution (Runtime)
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
=======
# Étape 1 : Construire l'application avec Maven
FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# On compile sans lancer les tests pour aller plus vite (ils ont déjà été validés par Jenkins)
RUN mvn clean package -DskipTests

# Étape 2 : Créer l'image finale légère avec juste le JRE et le JAR
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
# On copie le fichier .jar généré à l'étape 1
COPY --from=build /app/target/*.jar app.jar
# On expose le port 8080 (celui de Spring Boot)
EXPOSE 8080
# Commande pour lancer l'application
>>>>>>> origin/feature/prof-rattrapage
ENTRYPOINT ["java", "-jar", "app.jar"]