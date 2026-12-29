# Java Spring Boot REST API and Bun Next.js Mono-repository

This is a mono-repository that contains a Java Spring Boot REST API and a Bun Next.js frontend application. The repository is structured to facilitate development and deployment of both the backend and frontend components in a single codebase.

## Quick start

For local development, install JDK 25, Bun, Make, and Docker with the Compose plugin. Run these commands from the repository root:

```sh
cp .env.example .env
make install
make dev
```

Open http://localhost:3000 and click a method button to call the API. By default, the API listens on http://localhost:8080 and PostgreSQL is available on port 5432. Use `make api` and `make web` in separate terminals if you prefer to run the apps individually. Use `make db-down` to stop the local database container.

## Run with Docker Compose

With Docker Compose and Make installed, copy `.env.example` to `.env` if you haven't already, then run:

```sh
make docker-up
```

Compose builds and runs PostgreSQL, the API, and the web app. Open http://localhost:3000 with the default port settings. Run `make docker-down` to stop the stack.

## Test proxy routing with Caddy

Start the full stack with the optional `proxy` profile:

```sh
docker compose --profile full --profile proxy up --build
```

Once Spring and Next.js are ready, test both routes through Caddy:

```sh
curl -fsS -o /dev/null -w '%{http_code}\n' http://localhost:8081/
curl -fsS http://localhost:8081/api/v1/hello/Ada
```

The first request should print `200` from Next.js. The second should return `Hello, Ada!` from Spring. Caddy forwards `/api/*` with the path intact and sends other requests to Next.js. The demo buttons use the internal API URL, so use the direct API request to test the proxy.

Caddy listens on loopback for local testing. Set `CADDY_PORT` in `.env` if port 8081 is in use. Stop the stack with `docker compose --profile full --profile proxy down`.

## Configuration

The root `.env` supplies values to Make and Docker Compose. `POSTGRES_DB`, `POSTGRES_USER`, and `POSTGRES_PASSWORD` configure the database container. `POSTGRES_PORT`, `API_PORT`, and `WEB_PORT` control the published Docker ports.

The Next.js server uses `API_INTERNAL_URL` as its API base URL, including the version prefix:

| Where Next.js runs | API base URL |
| --- | --- |
| On your machine | `http://localhost:8080/api/v1` |
| In Docker Compose | `http://api:8080/api/v1` |

Compose sets the container URL in `compose.yaml`. If you start Next.js directly from `apps/web` and need to override the local default, set `API_INTERNAL_URL` in `apps/web/.env.local`.

## API demo

The [Spring controller](apps/api/src/main/java/com/example/helloworld/HelloWorldController.java) returns plain-text responses. The examples are stateless and require no authentication. The [Next.js server actions](apps/web/src/app/actions.ts) call the API when you click a button on the home page. The GET button calls both GET endpoints.

| Method | Path | Example JSON body |
| --- | --- | --- |
| GET | `/api/v1/hello` | |
| GET | `/api/v1/hello/{name}` | |
| POST | `/api/v1/hello` | `{"name":"Ada"}` |
| PUT | `/api/v1/hello/{name}` | `{"name":"Grace"}` |
| PATCH | `/api/v1/hello/{name}` | `{"name":"Lin"}` |
| DELETE | `/api/v1/hello/{name}` | |

Try a request directly with `curl http://localhost:8080/api/v1/hello/Ada`.

## Build and check

```sh
make build   # Build the Spring Boot JAR and Next.js production bundle
make test    # Run the Spring Boot tests (requires Docker for Testcontainers)
make lint    # Check the frontend with Biome
```

Run `make help` for the full command list.

## Project structure

```text
apps/api/      Spring Boot API, Gradle wrapper, and Flyway migrations
apps/web/      Next.js App Router, server actions, and HTTP method demo
infra/caddy/   Optional Caddy reverse proxy configuration
compose.yaml   PostgreSQL and full-stack Docker services
Makefile       Local development, build, and test commands
.env.example   Local configuration defaults
```

Add database migrations under [`apps/api/src/main/resources/db/migration`](apps/api/src/main/resources/db/migration).
