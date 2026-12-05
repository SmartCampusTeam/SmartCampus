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
ENTRYPOINT ["java", "-jar", "app.jar"]