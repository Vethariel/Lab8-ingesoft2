[![CI](https://github.com/Vethariel/Lab8-ingesoft2/actions/workflows/ci.yml/badge.svg)](https://github.com/Vethariel/Lab8-ingesoft2/actions/workflows/ci.yml)

# Laboratorio 8: Docker

Contenedores, imágenes, volúmenes, redes y Docker Compose sobre `prestamos-api`, el proyecto de los laboratorios 6 y 7 servido como API REST. Ingeniería de Software II (2016702), Universidad Nacional de Colombia, 2026-II.

`prestamos-api` es el préstamo de equipos del laboratorio. El dominio de `Prestamos-00` (el agregado `Prestamo`, la `CalculadoraMulta` y el caso de uso `SolicitarPrestamo`) no cambia: ahora lo usa una API Spring Boot con inicio de sesión por JWT y PostgreSQL. El historial de los laboratorios 6 y 7, incluidos los commits de cada ciclo de TDD y el pipeline de CI/CD, sigue en este repositorio.

## Ejecutar con Docker Compose

Solo hace falta Docker (Docker Desktop, o Docker Engine con el plugin `compose`) o Podman con `podman-compose`; con Podman, cada `docker` de abajo se escribe `podman`. No hay que instalar Java, Maven ni PostgreSQL. Las imágenes base se nombran completas (`docker.io/library/...`) para que Podman las encuentre sin preguntar el registro.

```bash
git clone https://github.com/Vethariel/Lab8-ingesoft2.git
cd Lab8-ingesoft2
cp .env.example .env          # y cambie los valores de prueba
docker compose up -d --build
```

La primera vez descarga las imágenes y construye la API, lo que tarda unos minutos. Cuando termina:

| Servicio | Dirección | Qué es |
| --- | --- | --- |
| `api` | <http://localhost:8080/api/v1/salud> | La API. Arranca cuando la base de datos está lista (`service_healthy`). |
| `db` | Puerto 5432, solo dentro de la red de Compose | PostgreSQL 17. Los datos viven en el volumen `datos-db`. |
| `adminer` | <http://localhost:8081> | Interfaz web de la base de datos: sistema PostgreSQL, servidor `db`, usuario y clave los de `.env`, base `prestamos`. |

```bash
docker compose ps             # estado: db debe estar "healthy"
docker compose logs api       # registros de la API
docker compose down           # detiene y borra los contenedores; los datos quedan en el volumen
docker compose down -v        # también borra el volumen: la base de datos empieza vacía
```

### Variables de entorno

`.env` no se sube al repositorio (está en el `.gitignore`); `.env.example` sí, con valores ficticios.

| Variable | Para qué sirve |
| --- | --- |
| `DB_USER` y `DB_PASSWORD` | Usuario y clave de PostgreSQL. Compose los pasa a `db` y a la API. |
| `JWT_SECRET` | Firma los tokens con HS256. Debe tener al menos 32 caracteres; si no, la API no arranca. |

## La API

| Método y ruta | Autenticación | Qué hace |
| --- | --- | --- |
| `GET /api/v1/salud` | No | Responde `200 {"estado":"ok"}` si la API está en pie. |
| `POST /api/v1/auth/registro` | No | Crea un usuario: `{"usuario": "...", "clave": "..."}` (clave de 8 caracteres o más). |
| `POST /api/v1/auth/login` | No | Devuelve el JWT: `{"token": "...", "tipo": "Bearer", "expiraEn": 3600}`. |
| `GET /api/v1/equipos` | No | El inventario de equipos. Se carga la primera vez que la base de datos está vacía. |
| `POST /api/v1/prestamos` | `Bearer` | Solicita un equipo: `{"equipoId": 1}`. Responde `201`, o `409` si el equipo no está disponible. |
| `GET /api/v1/prestamos` | `Bearer` | Los préstamos de quien inició sesión. |

Ejemplo con curl:

```bash
curl -X POST localhost:8080/api/v1/auth/registro -H 'Content-Type: application/json' \
  -d '{"usuario": "ana", "clave": "clave-de-prueba"}'
TOKEN=$(curl -s -X POST localhost:8080/api/v1/auth/login -H 'Content-Type: application/json' \
  -d '{"usuario": "ana", "clave": "clave-de-prueba"}' | sed 's/.*"token":"\([^"]*\)".*/\1/')
curl -X POST localhost:8080/api/v1/prestamos -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' -d '{"equipoId": 1}'
```

## Qué hay en el repositorio

| Ruta | Qué es |
| --- | --- |
| [pom.xml](pom.xml), [mvnw](mvnw) y [src/](src/) | El proyecto Maven `prestamos-api` y sus pruebas |
| [Dockerfile](Dockerfile) y [.dockerignore](.dockerignore) | La imagen de la API en dos etapas: construye con el JDK y ejecuta con el JRE, como usuario sin privilegios |
| [Dockerfile.simple](Dockerfile.simple) | La misma imagen en una sola etapa, solo para comparar tamaños |
| [compose.yaml](compose.yaml) y [.env.example](.env.example) | La API, PostgreSQL y Adminer con un solo comando |
| [.github/workflows/ci.yml](.github/workflows/ci.yml) | Integración continua (Laboratorio 7): `mvn -B verify` con Java 17 y 21 en cada push a `main` y en cada pull request |
| [.github/workflows/release.yml](.github/workflows/release.yml) | Entrega continua (Laboratorio 7): con una etiqueta `v*`, publica una release con el JAR |
| [.github/workflows/imagen.yml](.github/workflows/imagen.yml) | Con una etiqueta `v*`, publica la imagen en GitHub Container Registry con la versión y `latest` |
| [docs/informe.pdf](docs/informe.pdf) | El informe, con las evidencias E1 a E20 |
| [latex/](latex/) | La fuente del informe y sus capturas |

## Imagen publicada

Cada versión etiquetada queda en `ghcr.io/vethariel/lab8-ingesoft2`:

```bash
docker run -d -p 8080:8080 -e JWT_SECRET=<un-secreto-de-32-o-mas-caracteres> \
  ghcr.io/vethariel/lab8-ingesoft2:v0.8.0
curl -i http://localhost:8080/api/v1/salud
```

Sin `SPRING_DATASOURCE_URL`, la API usa H2 en memoria: sirve para probarla, pero los datos se pierden al detener el contenedor.

## Estructura del proyecto

| Ruta | Qué es |
| --- | --- |
| `src/main/java/co/edu/unal/prestamos/domain/` | Dominio: reglas de negocio, casos de uso y contratos. Sin red, base de datos ni framework. |
| `src/main/java/co/edu/unal/prestamos/data/` | Adaptadores que cumplen los contratos del dominio: JPA (H2 o PostgreSQL) y el cliente HTTP de la API de equipos. |
| `src/main/java/co/edu/unal/prestamos/api/` | Capa HTTP: controladores REST, seguridad con JWT y conexión del caso de uso con los adaptadores. |
| `src/test/java/co/edu/unal/prestamos/` | Pruebas unitarias y con dobles del dominio, de integración de `data` y de la API con MockMvc. |

## Desarrollo sin Docker

Requiere JDK 17 o superior. Maven lo trae el wrapper `./mvnw`.

```bash
# Todas las pruebas, el reporte de cobertura y sus metas: el mismo comando del pipeline de CI
./mvnw -B verify

# La API con H2 en memoria
JWT_SECRET=secreto-local-de-al-menos-32-caracteres ./mvnw spring-boot:run
```

`verify` también comprueba las metas de cobertura de líneas: al menos 80 % en todo el proyecto (propiedad `cobertura.minima` del `pom.xml`), 90 % en `domain` y 80 % en `data`. El reporte queda en `target/site/jacoco/index.html`.

## Informe

La fuente está en [latex/main.tex](latex/main.tex) y se compila con LuaLaTeX. El PDF queda en [docs/informe.pdf](docs/informe.pdf):

```bash
cd latex
latexmk
```

Las capturas van en `latex/capturas/`. Mientras falta una, el PDF muestra un recuadro con su nombre. latexmk no detecta que llegó una captura nueva, así que en ese caso hay que forzar la compilación con `latexmk -g`.
