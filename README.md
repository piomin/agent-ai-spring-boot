# agent-ai-spring-boot

`agent-ai-spring-boot` is a small full-stack sample built with Spring Boot, PostgreSQL, Keycloak, Vue, Docker Compose, Kubernetes manifests, and Skaffold.

## What is included

- Spring Boot REST API under `/api/v1/persons`
- PostgreSQL persistence with JPA
- JWT-protected endpoints via OAuth2 Resource Server
- Vue frontend for sign-in, listing people, and adding people
- Docker Compose for local development
- Kubernetes manifests and `skaffold.yaml` for local cluster deployment
- CircleCI pipeline for backend and frontend verification

## Person fields

The API stores a `Person` with:

- `id`
- `firstName`
- `lastName`
- `email`
- `phoneNumber`
- `birthDate`
- `city`
- `country`

## Local run with Docker Compose

```bash
docker compose up --build
```

Services:

- Backend: `http://localhost:8080`
- Frontend: `http://localhost:5173`
- Keycloak: `http://localhost:9090`
- PostgreSQL: `localhost:5432`

## Default local credentials

- Keycloak admin: `admin` / `admin`
- Demo application user: `demo` / `demo`

## Backend environment variables

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI`
- `APP_CORS_ALLOWED_ORIGINS`

## Frontend environment variables

- `VITE_API_BASE_URL`
- `VITE_OIDC_AUTHORITY`
- `VITE_OIDC_CLIENT_ID`
- `VITE_OIDC_SCOPE`

## Build and test

Backend:

```bash
mvn -q clean verify
```

Frontend:

```bash
cd frontend
npm install
npm run build
```

## Kubernetes with Skaffold

```bash
skaffold run
```

The Kubernetes and Skaffold assets deploy:

- Spring Boot API
- Vue frontend
- PostgreSQL
- Keycloak with an imported demo realm

## Notes

- The backend validates bearer JWTs issued by Keycloak.
- The frontend uses OAuth2/OIDC code flow and sends access tokens to the API.
- For simplicity, schema management uses Hibernate DDL updates instead of Flyway.
