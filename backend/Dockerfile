# ── Build stage ──
FROM maven:3.9-eclipse-temurin-17-alpine AS build
WORKDIR /app

# Layer 1: cache dependencies (only re-downloads when pom.xml changes)
COPY pom.xml .
RUN mvn dependency:resolve -B -q

# Layer 2: compile (only re-runs when source changes)
COPY src ./src
RUN mvn package -DskipTests -B -q

# ── Runtime stage (minimal JRE) ──
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-Xmx256m", "-jar", "app.jar"]
