# Caching Proxy

A lightweight HTTP reverse proxy built in plain Java 21 with Redis-backed response caching.

The project explores HTTP forwarding, caching semantics, connection reuse, concurrency, resilience and measurable application performance. It is a learning-oriented infrastructure project, not a general-purpose production gateway.

**Status:** documentation and design only. Implementation begins when the developer explicitly starts Phase 1. The commands below describe the intended interface, not an existing executable.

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

- JDK 21; Maven Wrapper (created during Phase 1; initial Maven installation or equivalent wrapper bootstrapping).
- Picocli, JDK HttpServer and HttpClient, Jackson, Redis and Jedis.
- Docker Engine and Docker Compose v2.
- JUnit 5, WireMock, Testcontainers, Git and GitHub Actions.
- curl and a shell; a reproducible load generator will be selected for Phase 12.

After setup is complete, `./mvnw test` runs unit tests and `./mvnw verify` runs the full suite with Docker. Planned distributable: executable Java 21 JAR with bundled dependencies, a CLI launcher, and a container image; exact usage will be recorded when verified.

## Documentation

| Document | Purpose |
|---|---|
| [AGENTS.md](AGENTS.md) | Standalone guided-development rules for Codex or another tutor. |
| [Project specification](docs/PROJECT.md) | CLI, scope, behavior, correctness and constraints. |
| [Architecture](docs/ARCHITECTURE.md) | Component boundaries, diagrams, and request flow. |
| [Roadmap](docs/ROADMAP.md) | Numbered learning checkpoints and phase acceptance criteria. |
| [Decisions](docs/DECISIONS.md) | Technical rationale and trade-offs. |

## Start guided development

Open the project directory in a terminal/Codex session. Extract this documentation bundle into the repository root, then give the tutor this prompt:

> Read AGENTS.md, docs/PROJECT.md, docs/ARCHITECTURE.md, docs/ROADMAP.md and docs/DECISIONS.md. Start Phase 1. List its substep titles and teach Step 1.1 only. Do not write files, run commands or proceed without my confirmation.

No application code is included in this starting bundle.
