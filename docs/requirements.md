# Requerimientos — Dashboard Docker

## Alcance (fase 1)

- Solo lecturas (GET).
- Sin autenticación de aplicación; solo `127.0.0.1`.
- Sin base de datos (sin JPA ni Flyway).

## Alcance (fase 4)

- Conexión al Docker MCP Server oficial de Docker para acceder a Docker Engine API.
- Fallback a `DockerRestClient` si Docker MCP no está disponible.
- El Docker MCP Server es una herramienta oficial de Docker (ejecutable `docker mcp`).
- Consumido por agentes de IA (Kiro, Cursor, Gemini, etc.) que pueden exponer Docker MCP.

## Tabla de requerimientos

| ID | Requirement | Type | Priority | Phase |
|----|-------------|------|----------|-------|
| R1 | Listar contenedores (GET /containers) | FR | High | 1 |
| R2 | Listar imágenes (GET /images) | FR | High | 1 |
| R3 | Listar volúmenes (GET /volumes) | FR | Medium | 1 |
| R4 | Listar redes (GET /networks) | FR | Medium | 1 |
| R5 | Inspeccionar contenedor (GET /containers/{id}) | FR | High | 1 |
| R6 | Inspeccionar imagen (GET /images/{id}) | FR | High | 1 |
| R7 | Ver logs acotados por tail (GET /containers/{id}/logs?tail=200) | FR | High | 1 |
| R8 | Escuchar solo en 127.0.0.1 | NFR | Critical | 1 |
| R9 | No exponer endpoints con comandos arbitrarios | NFR | Critical | 1 |
| R10 | Operaciones destructivas: confirmación explícita y auditoría | NFR | Critical | 3 |
| R11 | OpenAPI en /v3/api-docs; Swagger UI solo en dev | NFR | Medium | 1 |
| R12 | Fase 4: Detectar Docker MCP Server y usarlo si está disponible | FR | High | 4 |
| R13 | Fase 4: Fallback a DockerRestClient si Docker MCP no está disponible | FR | High | 4 |
| R14 | Fase 4: Reutilizar toda la lógica existente para ambas estrategias | FR | High | 4 |
| R15 | Fase 4: Configuración en application.yml y .kiro/settings/mcp.json | NFR | High | 4 |

## Decisiones tomadas

| ID | Decision | Rationale |
|----|----------|-----------|
| D1 | Fase 1 sin base de datos (sin JPA ni Flyway) | No hay usuarios, roles ni auditoría consultable |
| D2 | Fase 2: un único administrador con credenciales por variables de entorno | No justifica tabla de usuarios |
| D3 | Logs acotados con `tail` en fase 1 (sin streaming) | Evita bloqueos y complejidad prematura |
| D4 | Auditoría en memoria hasta fase 3 | Persistir recién cuando haya consulta histórica |
| D5 | Acceso a Docker por `/var/run/docker.sock` como proceso del host | Estándar local; el socket equivale a root |
| D6 | Fase 4: Conexión al Docker MCP Server oficial (ejecutable `docker mcp`) | Docker ya provee este servidor; no crear uno desde cero |
| D7 | Fase 4: Fallback a DockerRestClient si Docker MCP no está disponible | Garantiza funcionalidad sin importar configuración |
| D8 | Fase 4: Reutilizar toda la lógica existente | Evita duplicación; cada operación implementada una sola vez |
| D9 | Fase 4: Configuración en `.kiro/settings/mcp.json` y application.yml | Standard Kiro; automático al iniciar sesión |

## Decisiones tomadas

| ID | Decision | Rationale |
|----|----------|-----------|
| D1 | Fase 1 sin base de datos (sin JPA ni Flyway) | No hay usuarios, roles ni auditoría consultable |
| D2 | Fase 2: un único administrador con credenciales por variables de entorno | No justifica tabla de usuarios |
| D3 | Logs acotados con `tail` en fase 1 (sin streaming) | Evita bloqueos y complejidad prematura |
| D4 | Auditoría en memoria hasta fase 3 | Persistir recién cuando haya consulta histórica |
| D5 | Acceso a Docker por `/var/run/docker.sock` como proceso del host | Estándar local; el socket equivale a root |

## Decisiones abiertas

| ID | Decision | Why it is open |
|----|----------|----------------|
| O1 | Modelo de autenticación de fase 2 (usuario único vs roles futuros) | Depende de si habrá más de un operador |
| O2 | Streaming de logs en vivo (SSE vs WebSocket vs polling) | Se decide cuando el dashboard lo necesite |
| O3 | Alcance de la integración MCP | Fase 4; depende de disponibilidad de Docker MCP Server en entornos |
| O4 | Imágenes: pull vs build desde Dockerfile | Define qué endpoints de escritura hacen falta |
| O5 | Persistencia de auditoría | Solo si se requiere historial consultable |
| O6 | Framework MCP (langchain4j, langchain-java, etc.) | Depende de la implementación final |
