# Catalog Service
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# JAR собирается на этапе CI (mvn package)
COPY target/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
