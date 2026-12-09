# TaskHub

A small full-stack system: multi-module Spring Boot API, Angular UI and PostgreSQL.

```
Browser ─> UI (Angular static) ─┐
                                ├─ same origin ─> /api/*  Spring Boot ─> PostgreSQL
                                └─ /               static files
```

## Layout

| Path | What |
|---|---|
| `common/` | DTOs and enums shared by modules |
| `service/` | JPA entity, repository, business logic |
| `app/` | Runnable Spring Boot app: REST controller, config, Flyway migrations, tests |
| `ui/` | Angular app (`npm start` proxies `/api` to `localhost:8080`) |
| `deploy/` | Dockerfiles and Caddyfile |
| `.do/app.yaml` | DigitalOcean App Platform spec |
| `docker-compose.yml` | Whole stack on one machine |

## API

`GET /api/tasks[?status=TODO|IN_PROGRESS|DONE]`, `GET /api/tasks/{id}`, `POST /api/tasks`,
`PUT /api/tasks/{id}`, `DELETE /api/tasks/{id}`, `GET /actuator/health`.

## Run locally

Option A, everything in Docker:

```bash
cp .env.example .env     # set DB_PASSWORD
docker compose up -d --build
# open http://localhost
```

Option B, dev mode with hot reload:

```bash
docker run -d --name taskhub-db -p 5432:5432 \
  -e POSTGRES_DB=taskhub -e POSTGRES_USER=taskhub -e POSTGRES_PASSWORD=taskhub postgres:16
mvn -pl app -am spring-boot:run          # API on :8080
cd ui && npm ci && npm start             # UI on :4200
```

Tests: `mvn verify` (uses in-memory H2 in PostgreSQL mode).

## Deploy on DigitalOcean

**App Platform (managed):** edit `OWNER/REPO` in `.do/app.yaml`, then
`doctl apps create --spec .do/app.yaml`. This creates the backend service, the Angular static
site, a dev Postgres database and routes `/api` to the backend.

**Droplet:** create an Ubuntu 24.04 Droplet (2 GB+), install Docker, clone the repo, create `.env`
(set `DOMAIN` to a domain that points at the Droplet for automatic HTTPS), and run
`docker compose up -d --build`.
