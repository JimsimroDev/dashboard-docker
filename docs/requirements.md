# Requerimientos — Dashboard Docker

## Alcance (fase 1)

- Solo lecturas (GET).
- Sin autenticación de aplicación; solo `127.0.0.1`.
- Sin base de datos (sin JPA ni Flyway).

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
| O3 | Alcance de la integración MCP | Fase 4; operaciones sin definir |
| O4 | Imágenes: pull vs build desde Dockerfile | Define qué endpoints de escritura hacen falta |
| O5 | Persistencia de auditoría | Solo si se requiere historial consultable |
