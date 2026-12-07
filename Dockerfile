# syntax=docker/dockerfile:1
FROM maven:3.10.0-eclipse-temurin-27 AS construccion
WORKDIR /app
COPY pom.xml .
RUN mvn -B -ntp dependency:go-offline
COPY src ./src
RUN mvn -B -ntp -DskipTests package

FROM eclipse-temurin:25-jre
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && apt-get clean \
    && rm -rf /var/lib/apt/lists/* \
    && useradd --system --uid 10001 --home /app pagos \
    && mkdir -p /data && chown pagos /data
WORKDIR /app
COPY --from=construccion /app/target/qa-piloto-pagos-*.jar app.jar
USER pagos
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
