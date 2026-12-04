# syntax=docker/dockerfile:1.6
#
# Builds and runs the RLA Portal. From the repository root:
#   docker build -t rla-portal .
# or let docker-compose.yml do it: docker compose up -d --build
#
# The compiled front-end assets (static/js/bundle.js, css/main.css) are
# committed, so this build does not need Node.

# ---- Build stage -------------------------------------------------------------
FROM maven:3.8.8-eclipse-temurin-11 AS build
WORKDIR /build
COPY pom.xml ./
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -q package -Dmaven.test.skip=true

# ---- Runtime stage -----------------------------------------------------------
FROM eclipse-temurin:11-jre
WORKDIR /app

# Vocabulary CSVs are read from the file system
COPY src/main/resources/codeFiles/ /app/codeFiles/
# Spring Boot automatically loads ./config/application.properties from the
# working directory; all values are overridable with environment variables.
COPY src/main/resources/application.properties.sample /app/config/application.properties
COPY --from=build /build/target/rla_portal.jar /app/rla_portal.jar

ENV RLA_CODE_FILES_DIR=/app/codeFiles \
    RLA_PORTAL_DATA_PATH=/app/data/ \
    JAVA_OPTS="-Xms256m -Xmx1g"

RUN useradd --system --uid 10001 rla && mkdir -p /app/data && chown -R rla /app
USER rla

EXPOSE 8090
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/rla_portal.jar"]
