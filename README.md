# Caching Proxy

A lightweight HTTP reverse proxy built in plain Java 21 with Redis-backed response caching.

The project explores HTTP forwarding, caching semantics, connection reuse, concurrency, resilience and measurable application performance. It is a learning-oriented infrastructure project, not a general-purpose production gateway.

The Java 21 Maven scaffold, first unit test, and local Redis service are in place. The proxy commands below describe the planned CLI.

## Planned usage

Start a configurable proxy:

```sh
caching-proxy --port 3000 --origin https://dummyjson.com --ttl 60
curl -i http://localhost:3000/products/1
```

The request is sent to the fixed origin path `/products/1`. An eligible cold response is labeled `X-Cache: MISS`; subsequent valid cached responses are labeled `X-Cache: HIT`. Requests or responses outside the cache policy, including Redis failures, are labeled `X-Cache: BYPASS`. Public APIs can change their caching headers: the dummyjson.com example is illustrative, not a promise of a hit. The deterministic demo uses a controlled WireMock origin returning an explicitly public fresh response.

Clear version-1 proxy response entries from Redis (stop proxy instances first for deterministic maintenance):

```sh
caching-proxy --clear-cache --redis-host localhost --redis-port 6379
```

Planned flags: `--origin`, `--port` (3000), `--bind` (127.0.0.1), `--ttl` (60 seconds), `--redis-host` (localhost), `--redis-port` (6379), `--clear-cache`, `--help`, `--version`.

## Stack and prerequisites

- JDK 21 and the included Maven Wrapper.
- Picocli, JDK HttpServer and HttpClient, Jackson, Redis and Jedis.
- Docker Engine and the Docker Compose plugin (v2 or v5).
- JUnit 5, WireMock, Testcontainers, Git and GitHub Actions.
- curl and a shell; a reproducible load generator will be selected for Phase 12.

`./mvnw test` runs the unit tests. `./mvnw verify` runs the Maven verification lifecycle. The Redis integration tests will require Docker when they are added. The planned distribution includes an executable Java 21 JAR with bundled dependencies, a CLI launcher, and a container image.

## Local Redis lab

The [Compose file](compose.yml) defines a `redis` service pinned to `redis:8.8.6-trixie`. It publishes TCP port `6379` on `127.0.0.1`.

From the project root, start the service and check that Redis responds with `PONG`.

```sh
docker compose up -d --wait --wait-timeout 45 redis
docker compose exec -T redis redis-cli PING
```

The cache is disposable. Scheduled snapshots and append-only persistence are disabled, and `/data` uses temporary storage. `docker compose stop redis` stops the service and discards cached keys. `docker compose down` removes the project's container and network.

## Documentation

These files are part of the local guided-development workspace.

| Document | Purpose |
|---|---|
| [AGENTS.md](AGENTS.md) | Standalone guided-development rules for Codex or another tutor. |
| [Project specification](docs/PROJECT.md) | CLI, scope, behavior, correctness and constraints. |
| [Architecture](docs/ARCHITECTURE.md) | Component boundaries, diagrams, and request flow. |
| [Roadmap](docs/ROADMAP.md) | Numbered learning checkpoints and phase acceptance criteria. |
| [Decisions](docs/DECISIONS.md) | Technical rationale and trade-offs. |

## Start guided development

Open the project directory in a terminal or Codex session. Resume at the first unfinished step in the local roadmap and follow the workflow in `AGENTS.md`.
