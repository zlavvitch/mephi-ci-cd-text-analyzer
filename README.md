# Text Analyzer

Java 17 application for text analysis.

Repository:
https://github.com/zlavvitch/mephi-ci-cd-text-analyzer

## Technologies

- Java 17
- Maven
- JUnit 5
- Docker multistage build
- GitHub Actions
- GitHub Container Registry (GHCR)

## Build and unit tests

mvn clean verify

## Build Docker image

docker build -t text-analyzer:1.1.0 .

## Run HTTP API locally

docker run -d --rm \
  --name text-analyzer-api \
  -p 127.0.0.1:8081:8080 \
  text-analyzer:1.1.0

## API endpoints

Health check:

curl http://127.0.0.1:8081/health

Text analysis:

curl -G \
  --data-urlencode "text=Hello world" \
  http://127.0.0.1:8081/analyze

Expected response:

{"characters":11,"words":2,"lines":1}

## E2E tests

./tests/e2e/test-api.sh text-analyzer:1.1.0

## Published image

Registry: GitHub Container Registry

Image:
ghcr.io/zlavvitch/mephi-ci-cd-text-analyzer:1.1.0

Pull:
docker pull ghcr.io/zlavvitch/mephi-ci-cd-text-analyzer:1.1.0

Run:
docker run -d --rm \
  --name text-analyzer-api \
  -p 127.0.0.1:8081:8080 \
  ghcr.io/zlavvitch/mephi-ci-cd-text-analyzer:1.1.0

The 1.1.0 image will be available after the
updated GitHub Actions workflow publishes it.

## CI/CD pipeline

Workflow: .github/workflows/ci-cd.yml

Triggers:
- Push to main
- Pull request to main
- Manual workflow_dispatch

Security:
- CodeQL (SAST)
- Trivy (SCA)
- Gitleaks (secret scanning)

Testing:
- JUnit unit tests
- Docker API E2E tests

Build:
- Maven
- Multistage Docker
- Multi-platform images (amd64/arm64)

Deployment:
- Ansible deployment will be added
  in the next project stage.
