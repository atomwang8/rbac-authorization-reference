# One-image demo: Vue build -> Spring Boot jar -> JRE.
#   docker compose --profile demo up --build
# Runs the demo profile (simulated IdP). Never expose it publicly.

FROM node:24-alpine AS frontend
WORKDIR /build/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY frontend/ ./
# vite.config.js writes to ../backend/src/main/resources/static
RUN mkdir -p /build/backend/src/main/resources && npm run build

FROM maven:3.9-eclipse-temurin-21 AS backend
WORKDIR /build/backend
COPY backend/pom.xml ./
RUN mvn -B -q dependency:go-offline -DskipTests || true
COPY backend/src ./src
COPY --from=frontend /build/backend/src/main/resources/static ./src/main/resources/static
RUN mvn -B -q package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=backend /build/backend/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
