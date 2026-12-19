# AGENTS.md — Dashboard Docker

> Working agreement for AI agents in this repository. The *how* lives in the
> `java-spring-*` skill pack (`spring-backend-blueprint` is the entry point);
> this file supplies the *what* (project profile) and the non-negotiables.

## 1. Project profile

- **Project name / slug:** dashboard-docker
- **Business goal (one paragraph):** API REST propia que envuelve la Docker Engine API para
  consultar recursos de Docker (contenedores, imágenes, volúmenes y redes) y, en fases
  posteriores, operarlos. En fase 1 es read-only: listados, inspección y logs acotados. Un
  dashboard Angular la consumirá más adelante. Corre como proceso del host para acceder al
  socket de Docker y no expone comandos arbitrarios.
- **Core entities / bounded contexts:** Container, Image, Volume, Network, LogEntry,
  Operation (audit). Son recursos de Docker, no entidades JPA.
- **Actors & external systems:** Administrador del sistema (único usuario en fase 1).
  Docker Engine (`/var/run/docker.sock`), Docker MCP Server (fase 4), dashboard Angular (fase 5).
- **Quality attributes:** exposición solo en localhost; ninguna operación destructiva sin
  confirmación explícita; auditoría de operaciones; latencia de listados a definir en fase 1.
- **Constraints:** proceso en el host; socket local; sin cloud; MVP read-only; un
  desarrollador; sin costos por servicios externos.
- **External integrations:** Docker Engine API (unix socket); Docker MCP Server (fase 4);
  dashboard Angular (fase 5, otro repo).
- **Open decisions:** ver `docs/requirements.md` → Decisiones abiertas (O1–O6): modelo de
  autenticación de fase 2, streaming de logs en vivo, alcance de MCP, pull vs build de
  imágenes, persistencia de auditoría, framework MCP.

## 2. Stack baseline

- **Java 21**, **Spring Boot 3.5.x**, Maven wrapper (`./mvnw`).
- **Spring MVC** (`spring-boot-starter-web`) with springdoc `-webmvc-ui`; controllers return
  `ResponseEntity`. WebFlux is not used in this project.
- **PostgreSQL 17** + **Flyway** migrations (`ddl-auto: validate`) — **not used in phase 1**,
  which has no persistence.
- **Hexagonal (ports & adapters), single module**, mirroring `powerup-arquetipo`:
  ```
  <base>
  ├── domain/          # api (inbound ports), spi (outbound ports), model, usecase, exception
  ├── application/     # dto/request|response, handler + impl, mapper
  └── infrastructure/  # input/rest, out/<technology>/{adapter,mapper,repository},
                       # configuration, documentation, exceptionhandler
  ```
- **Dependency rule:** `infrastructure → application → domain`; `domain` imports no
  Spring/JPA/HTTP. Use cases are plain classes wired in `BeanConfiguration`.
- **Phase 1 outbound adapter:** `infrastructure/out/docker` (no JPA adapter yet).
- **API contract:** OpenAPI 3 served with springdoc 2.x, versioned in `docs/api/`.
- **Config:** `application.yml`; secrets only through environment variables.
- **Free-tier:** nothing that requires a paid plan to run locally.

## 3. Skills & agents to use

- Entry point: **`spring-backend-blueprint`** — it defines the pipeline and routes the rest.
- Pipeline (load each focused skill as you reach its stage):
  `java-spring-requirements` → `java-spring-architecture` → `java-spring-data` →
  `java-spring-api` → `java-spring-integration` → `java-spring-messaging` →
  `java-spring-resilience` → `java-spring-observability` → `java-spring-security` →
  `java-spring-delivery` → `java-spring-docs`.
- Skip a stage the brief does not need: phase 1 skips `java-spring-data` (no persistence)
  and `java-spring-messaging` (no async).
- After each stage, run its **audit agent** for an independent read-only review:
  `audit-security`, `audit-messaging`, `audit-resilience`, `audit-observability`,
  `audit-delivery`, `audit-docs`. They return a findings table; fix blockers, list the rest.

## 4. Conventions

- **Artifact language:** English — code comments, Javadoc, commit messages, PR descriptions,
  OpenAPI text. Project docs under `docs/` and the profile in this file may be written in
  Spanish. Domain class names may follow the team's ubiquitous language; technical suffixes
  stay English (`ContainerRequestDto`, `ContainerUseCase`).
- **Commits:** Conventional Commits. No `Co-Authored-By` or AI attribution.
- **Never** leak framework types into `domain`/`application`; never log PII or secrets.
- **Dates/times:** UTC, ISO-8601.
- **Money/decimals:** never `double` for money; use `BigDecimal` with explicit currency.

## 5. Working agreement

- Ask **one** focused question only for a real blocking product decision; otherwise state
  assumptions and proceed.
- **Test-first** for behavior changes: observe RED, implement GREEN, keep existing tests
  green. Unit (`*Test`) + integration (`*IT`).
- Prefer the smallest safe increment; do not add unrequested capabilities.
- Never run destructive or live/publishing operations without explicit consent.
- Keep docs honest: one **ADR per architectural decision**, C4 diagrams show only what
  exists today.

## 6. Docs map

- `docs/requirements.md` — scope, requirements table, decisions taken and open.
- `docs/architecture.md` — stack, package tree, key decisions.
- `docs/adr/` — Architecture Decision Records (Nygard format, immutable).
- `docs/api/openapi.yaml` — API contract.
- `docs/` — other design/audit documents (security, performance).

---

_Generated from the Java/Spring/Postgres skill pack. Keep this file short and current._
