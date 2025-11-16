# Multi-stage build para notification-service
FROM maven:3.9.6-eclipse-temurin-21 as build

WORKDIR /app

# Copiar pom.xml primero para aprovechar el cache de Docker
COPY pom.xml .
RUN mvn -q -e dependency:go-offline

# Copiar código fuente y compilar
COPY src ./src
RUN mvn -q -e package -DskipTests

# Stage final - runtime
FROM eclipse-temurin:21-jre

WORKDIR /app

# Copiar JAR desde el stage de build
COPY --from=build /app/target/notification-service-0.0.1-SNAPSHOT.jar app.jar

# Exponer puerto por defecto
EXPOSE 8082

# Comando para ejecutar la aplicación
CMD ["java", "-jar", "/app/app.jar"]
