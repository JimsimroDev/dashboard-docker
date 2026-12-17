# 001 - Docker Connectivity Decision (Fase 1)

## Status
Accepted

## Context
El proyecto dashboard-docker necesita conectarse al daemon de Docker en un entorno Windows. La aplicación se ejecuta como proceso host para acceder al socket de Docker y no expone comandos arbitrarios. Fase 1 es read-only: listados, inspección y logs acotados. No hay persistencia (PostgreSQL/Flyway) en esta fase.

## Decision
Usar configuración explícita de `DOCKER_HOST=npipe://./pipe/docker_engine` como variable de entorno del sistema Windows, aprovechando que `Test-Path \\.\pipe\docker_engine` retorna `True`. La aplicación establece esta variable al inicio antes de cargar Spring Boot (`DashboardDockerApplication.main()`). El server se binds a `127.0.0.1` solo por configuración `server.address` en `application.yml`.

## Consequences
- ✅ Conexión Docker garantizada en Windows usando Named Pipe seguro
- ✅ Seguridad: server bind a 127.0.0.1 solo (no expone puertos TCP)
- ✅ Arquitectura hexagonal mantenida (DockerRestClient + DockerClientHttpRequestFactory)
- ✅ Fase 1 read-only sin complejidad de persistencia
- ❌ Requiere configuración inicial: usuario debe setear `DOCKER_HOST` en variable de entorno sistema Windows
- ❌ No aplicable a Linux/macOS (usarían `unix:///var/run/docker.sock`)

## Alternatives Considered
1. **TCP exposición (tcp://127.0.0.1:2375)**: Descartado - insecure, expone daemon sin encriptación.
2. **Detección automática OS**: Descartada en este entorno - JVM no abre named pipe como PowerShell.
3. **Named Pipe explícito (elegido)**: Balance entre seguridad y confiabilidad para fase 1.

## Roadmap
- Fase 1: Conexión Docker read-only con configuración explícita
- Fase 2 (opcional): Agregar PostgreSQL/Flyway para persistencia/auditoría si se requiere

## Related
- DashboardDockerApplication.java: `resolveDockerHost()` setting system property
- application.yml: `server.address: 127.0.0.1`, `docker.host: ${DOCKER_HOST:}`
- NamedPipeRequestGuard: serializa requests sobre el pipe

## References
- Docker Desktop Windows Named Pipe: `\\.\pipe\docker_engine`
- Application config: `server.address: 127.0.0.1`
- Architecture: Hexagonal (ports & adapters), Phase 1 read-only