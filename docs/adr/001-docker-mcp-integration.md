# ADR 001: Docker MCP Integration

## Context

El proyecto necesita conectarse a Docker Engine API utilizando el **Docker MCP Server** oficial de Docker. Docker MCP Server es una herramienta que Docker provee para exponer su API mediante el protocolo Model Context Protocol (MCP).

Actualmente, el proyecto usa `DockerRestClient` que consume directamente la Docker Engine API a través del socket Unix o named pipe. Esta estrategia funciona para la fase 1, pero para la fase 4 queremos aprovechar el Docker MCP Server que puede estar disponible en el entorno del usuario.

## Decision

Implementar una integración con Docker MCP Server como fuente principal para acceder a Docker Engine API:

1. **Docker MCP Server** - El servidor MCP oficial de Docker (ejecutable `docker mcp`)
2. **Fallback a DockerRestClient** - Si Docker MCP no está disponible, usar REST directo
3. **Reutilizar lógica** - Mantener `DockerRestClient` como fallback principal
4. **Adapter pattern** - Crear `DockerMcpClient` que implemente la misma interfaz que `DockerRestClient`

### Estrategia de Implementación

```
infrastructure/
└── out/
    ├── docker/
    │   ├── DockerRestClient.java            ← Fallback: REST directo
    │   └── DockerMcpClient.java             ← Primary: Docker MCP Server
    └── mcp/
        └── DockerMcpConnectionFactory.java  ← Factory para crear conexión MCP
```

### Flujo de Conexión

```
DockerClientHttpRequestFactory
    │
    ├─▶ Try Docker MCP Server (via MCP client)
    │   └─▶ If available → Use Docker MCP
    │
    └─▶ Fallback to DockerRestClient (direct socket/named pipe)
        └─▶ If Docker MCP unavailable → Use REST
```

### Configuración

```yaml
# application.yml
docker:
  mcp:
    enabled: ${DOCKER_MCP_ENABLED:true}  # Habilitar/deshabilitar MCP
    server: ${DOCKER_MCP_SERVER:docker}  # Nombre del servidor MCP en .kiro/settings/mcp.json
```

```json
// .kiro/settings/mcp.json
{
  "mcpServers": {
    "docker": {
      "command": "docker",
      "args": ["mcp"]
    }
  }
}
```

### Flujo de Datos

```
Cliente HTTP
    │
    ├─▶ DockerRestClient (primary)
    │   │
    │   ├─▶ DockerMcpClient (si Docker MCP está disponible)
    │   │   └─▶ Docker MCP Server (docker mcp)
    │   │       └─▶ Docker Engine API
    │   │
    │   └─▶ DockerClientHttpRequestFactory (fallback)
    │       └─▶ Docker Engine API (direct socket/named pipe)
```

## Status

Proposed - Esperando aprobación para implementar.

## Date

2026-12-14

## Consecuences

### Positivas
- Permite usar Docker MCP Server oficial si está disponible en el entorno
- Mantiene `DockerRestClient` como fallback seguro
- Reutiliza toda la lógica existente
- Facilita migración gradual a MCP sin romper funcionalidad
- Aprovecha las herramientas MCP que Docker ya provee

### Negativas
- Aumenta complejidad de configuración
- Requiere que el usuario tenga Docker MCP Server instalado (Docker Desktop 4.25+)
- Puede haber latencia adicional si se usa MCP vs REST directo