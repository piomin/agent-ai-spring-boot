# agent-ai-spring-boot

`agent-ai-spring-boot` is a Spring Boot 4 REST API secured with OAuth2 JWT, backed by PostgreSQL, and ready to run locally with Docker Compose or on Kubernetes with Skaffold.

## Features

- CRUD API for `Person` resources under `/api/v1/persons`
- PostgreSQL persistence with Spring Data JPA
- OAuth2 Resource Server security with JWT validation against Keycloak
- Maven build, CircleCI verification, Docker image, and Kubernetes manifests

## Person Model

Each person stores:

- `id`
- `firstName`
- `lastName`
- `email`
- `phoneNumber`
- `city`
- `country`
- `birthDate`

## Run Locally

Start PostgreSQL, Keycloak, and the application:

```bash
docker compose up --build
```

The services will be available at:

- API: `http://localhost:8080`
- Keycloak: `http://localhost:8081`

## Get A JWT

The imported Keycloak realm is `people-realm` and includes:

- client: `people-api-client`
- username: `app-user`
- password: `app-user-password`

Request a token:

```bash
TOKEN=$(curl -s --request POST \
  --url http://localhost:8081/realms/people-realm/protocol/openid-connect/token \
  --header 'Content-Type: application/x-www-form-urlencoded' \
  --data 'grant_type=password' \
  --data 'client_id=people-api-client' \
  --data 'username=app-user' \
  --data 'password=app-user-password' | jq -r '.access_token')
```

Create a person:

```bash
curl --request POST \
  --url http://localhost:8080/api/v1/persons \
  --header "Authorization: Bearer $TOKEN" \
  --header 'Content-Type: application/json' \
  --data '{
    "firstName": "Jane",
    "lastName": "Doe",
    "email": "jane.doe@example.com",
    "phoneNumber": "+48123123123",
    "city": "Warsaw",
    "country": "Poland",
    "birthDate": "1990-05-01"
  }'
```

## Run The App Without Docker

If PostgreSQL and Keycloak are already running through Docker Compose, you can start only the application with:

```bash
mvn spring-boot:run
```

The default application configuration already points to:

- PostgreSQL on `localhost:5432`
- Keycloak on `localhost:8081`

## Test

```bash
mvn clean verify
```

Tests use an H2 profile for fast verification, while the application itself is configured for PostgreSQL in local, containerized, and Kubernetes environments.

## Kubernetes With Skaffold

Build and deploy everything to your current Kubernetes context:

```bash
skaffold dev
```

Skaffold port-forwards:

- API to `http://localhost:8080`
- Keycloak to `http://localhost:8081`

## CI

CircleCI configuration lives in `.circleci/config.yml` and runs:

```bash
mvn -B -ntp clean verify
```
