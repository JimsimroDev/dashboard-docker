# Docker Deck — Frontend (Angular)

Panel read-only para el backend `dashboard-docker` (Spring Boot, `/api/v1`).
Una pantalla por controller. Tema oscuro violeta, animaciones 3D sutiles, sin dependencias pesadas.

## Requisitos

- Node 20+/22+ (probado con Node 26)
- Backend corriendo en `http://127.0.0.1:8080`

## Levantar el backend

```bash
cd ..            # carpeta dashboard-docker (raíz del backend)
./mvnw spring-boot:run
```

## Levantar el frontend

```bash
npm install      # solo la primera vez
npm start        # ng serve → http://localhost:4200
```

El dev server usa `proxy.conf.json`: todas las llamadas a `/api/*` se reenvían a
`http://127.0.0.1:8080`. Eso evita el problema de CORS, porque el backend **no** tiene
configuración de CORS (fase 1, solo `127.0.0.1`).

## Pantallas

| Ruta            | Controller        | Qué muestra                                            |
| --------------- | ----------------- | ------------------------------------------------------ |
| `/`             | HealthController  | Estado del backend + contadores por módulo            |
| `/containers`   | ContainerController | Lista con búsqueda, estado y puertos                 |
| `/containers/:id` | ContainerController | Detalle + panel de logs con selector de `tail`      |
| `/images`       | ImageController   | Lista de imágenes (tamaño, tag)                        |
| `/images/:id`   | ImageController   | Detalle de imagen                                      |
| `/networks`     | NetworkController | Redes, driver, scope y contenedores conectados         |
| `/volumes`      | VolumeController  | Volúmenes, driver, scope y cantidad de contenedores    |

## Build / tests

```bash
npm run build
npm test
```

## Diseño

- Primarios: `#C267D4`, `#986FA1`
- Secundarios: `#382A3B`, `#2F1A33`
- Tokens en `src/styles.scss` (`:root`).
- Animaciones: tilt 3D por puntero con retorno por spring (`tilt.directive.ts`), orbes de fondo
  con CSS, entradas `fade-rise`. Sin three.js ni librerías de física.
