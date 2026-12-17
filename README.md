# Text Analyzer

Java 17 console application for analyzing text.

## Technologies
- Java 17
- Maven
- JUnit 5
- Docker (multistage build)
- GitHub Actions
- GitHub Container Registry (GHCR)

## Local build

    mvn clean verify

## Local Docker build

    docker build -t text-analyzer:1.0.0 .

## Published Docker image

Registry: GitHub Container Registry (GHCR)

Image: ghcr.io/zlavvitch/mephi-ci-cd-text-analyzer:1.0.0

Download:

    docker pull ghcr.io/zlavvitch/mephi-ci-cd-text-analyzer:1.0.0

Run:

    docker run --rm ghcr.io/zlavvitch/mephi-ci-cd-text-analyzer:1.0.0 "Hello world"

Expected output:

    Characters: 11
    Words: 2
    Lines: 1

## CI/CD

Workflow: .github/workflows/ci-cd.yml

Triggers:
- Push to main
- Pull request to main
- Manual workflow_dispatch

Jobs:
1. Build, test and upload Java JAR artifact.
2. Build and push multi-platform Docker image to GHCR.

Docker publishing runs after successful tests and is skipped for pull requests.

The Dockerfile uses two stages:
- Build stage: Maven and JDK 17.
- Runtime stage: JRE 17 and application JAR only.
