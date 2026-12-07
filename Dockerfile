FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY auth-admin/pom.xml auth-admin/pom.xml
RUN mvn -f auth-admin/pom.xml dependency:go-offline -B
COPY auth-admin/src auth-admin/src
RUN mvn -f auth-admin/pom.xml clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/auth-admin/target/smartcampus-auth-admin-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]