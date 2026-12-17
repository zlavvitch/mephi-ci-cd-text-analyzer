# Stage 1: Build Java application
FROM maven:3.10.2-eclipse-temurin-17 AS build

WORKDIR /workspace

COPY pom.xml .
RUN mvn --batch-mode --no-transfer-progress dependency:go-offline

COPY src ./src

RUN mvn --batch-mode --no-transfer-progress clean verify

# Stage 2: Run application
FROM eclipse-temurin:17-jre AS runtime

WORKDIR /app

COPY --from=build /workspace/target/text-analyzer-1.0.0.jar app.jar

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
