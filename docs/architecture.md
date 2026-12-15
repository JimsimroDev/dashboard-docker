# Architecture — Dashboard Docker

## Stack

- Java 21
- Spring Boot 3.5.0
- Maven (wrapper)
- Lombok 1.18.36+
- MapStruct 1.6.3
- springdoc-openapi 2.3.0 (OpenAPI 3, Swagger UI)
- Docker Engine API (socket /var/run/docker.sock)

## Package tree

```
com.dashboarddocker/
├── DashboardDockerApplication.java
│
├── domain/                                  ← business core, framework-free
│   ├── api/
│   │   └── IHealthServicePort.java          ← inbound port
│   ├── spi/
│   │   └── IHealthPersistencePort.java      ← outbound port
│   ├── model/                               ← domain models (none yet)
│   ├── usecase/
│   │   └── HealthUseCase.java               ← implements ServicePort
│   └── exception/
│       ├── DomainException.java
│       └── NoDataFoundException.java
│
├── application/                             ← orchestration, DTO boundary
│   ├── dto/
│   │   ├── request/                         ← request DTOs
│   │   └── response/                        ← response DTOs
│   ├── handler/                             ← IHandler / Handler (no Spring)
│   ├── mapper/                              ← MapStruct mappers
│   └── impl/                                ← handler implementations
│
└── infrastructure/                          ← adapters and wiring
    ├── configuration/
    │   └── BeanConfiguration.java           ← @Bean definitions
    ├── documentation/
    │   └── OpenApiConfiguration.java
    ├── exceptionhandler/
    │   ├── ControllerAdvisor.java           ← @ControllerAdvice
    │   └── ExceptionResponse.java
    ├── input/rest/
    │   └── HealthController.java            ← REST endpoint
    └── out/docker/                          ← Docker adapters
        └── DockerHealthAdapter.java
```

## Dependency rule

`infrastructure → application → domain`. Never the reverse. `domain` imports **no** Spring,
JPA, Jackson or Lombok annotation; it is plain Java.

## Key decisions

| ID | Decision | Rationale |
|----|----------|-----------|
| D1 | Fase 1 sin base de datos | No hay múltiples usuarios, roles o auditoría consultable. Se mantiene simple. |
| D2 | Docker Engine API vía socket /var/run/docker.sock (equivalente a root) | Es el estándar para acceso local al daemon. Se mitiga escuchando solo en localhost y validando estrictamente las operaciones. |
| D3 | Log acotado con tail (nada de streaming infinito en fase 1) | Evita bloqueos por logs muy largos. Se puede extender en fases posteriores. |
| D4 | Sin tabla de usuarios en fase 2 (único administrador) | Simplifica la autenticación. Se justifica una base de datos si hay múltiples usuarios o roles persistentes. |
| D5 | Auditoría en memoria (hasta fase 3) | Se registra la operación, usuario y timestamp. Se persiste si se justifica una consulta posterior. |

## Flow (health check)

```
HealthController → IHealthServicePort (HealthUseCase) → IHealthPersistencePort (DockerHealthAdapter)
```

## Configuration

- `server.address=127.0.0.1` (localhost only)
- `server.port=8080`
- `springdoc.api-docs.path=/v3/api-docs`
- `springdoc.swagger-ui.path=/swagger-ui/index.html`