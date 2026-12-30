<div align="center">

# Texaco Station Manager

**A practical inventory foundation for service station operations.**

[English](#overview) · [Español](#versión-en-español)

</div>

---

## Overview

Texaco Station Manager is a compact service station inventory application. Its first release establishes the product and stock management domain behind a clean separation of responsibilities, with an in-memory adapter that keeps the core straightforward to run and verify.

The project is structured to evolve toward a production-style service station platform. The current scope is intentionally focused on product inventory; the architecture and roadmap identify the next capabilities without implying they are already available.

### Current capabilities

- Register, list, find, and remove products.
- Increase and decrease stock with quantity and availability checks.
- Identify products at or below their configured minimum stock.
- Run unit tests for the domain model, product application service, and in-memory persistence adapter.

### Architecture at a glance

```mermaid
flowchart LR
    Main[Console entry point] --> Service[ProductService]
    Service --> Model[Product domain model]
    Service --> Port[ProductRepository interface]
    Port -. implemented by .-> Memory[InMemoryProductRepository]
    Tests[JUnit 5 tests] --> Model
    Tests --> Memory
```

The application service coordinates use cases through the `ProductRepository` contract. The domain model owns product validation and stock rules, while the current infrastructure adapter stores products in a process-local `HashMap`.

### Technology

| Area | Current implementation |
| --- | --- |
| Language | Java 17 |
| Build | Maven multi-module project |
| Tests and coverage | JUnit Jupiter 5, Mockito 5, JaCoCo |
| Application persistence | In-memory repository |
| Local infrastructure | PostgreSQL 17 via Docker Compose |
| Entry point | Java console application |

## Getting started

### Requirements

- JDK 17
- Apache Maven
- Docker Engine with the Docker Compose plugin (for local PostgreSQL)
- IntelliJ IDEA (recommended, optional)
- SDKMAN (optional, for selecting the project JDK)

The `.sdkmanrc` file selects the project's Java 17 distribution when SDKMAN environment auto-switching is enabled and the configured version is installed locally.

### Build and verify

```bash
mvn clean verify
```

`verify` runs the unit tests, generates JaCoCo reports, and enforces minimum coverage of 90% for lines and 85% for branches. Reports are written to `station-service/target/site/jacoco/` in HTML, XML, and CSV formats. The console `Main` class is excluded from the coverage thresholds.

To run the sample workflow, open the Maven project in IntelliJ IDEA and run `com.texaco.station.Main`. The current package is not configured as a standalone executable JAR.

### Start local PostgreSQL

The Compose configuration starts PostgreSQL 17 for local development. The Java application still uses the in-memory repository; it does not connect to PostgreSQL yet.

```bash
cp .env.example .env
docker compose up -d
docker compose ps
```

The database is exposed on `127.0.0.1` using the port and credentials in `.env`. Change the example password for your local environment before starting the container. The named `postgres_data` volume keeps database files across container restarts. Stop the service with `docker compose down`; removing the volume with `docker compose down --volumes` also deletes the local database data.

## Project layout

```text
.
├── pom.xml                         # Parent Maven project and shared versions
└── station-service/
    ├── pom.xml                     # Inventory service module
    └── src/
        ├── main/java/com/texaco/station/
        │   ├── Main.java           # Composition root and sample workflow
        │   ├── application/        # Product use cases
        │   ├── domain/             # Product rules and repository contract
        │   └── infrastructure/     # In-memory repository adapter
        └── test/java/com/texaco/station/
            ├── application/        # Product service use case tests
            ├── domain/             # Product behavior tests
            └── infrastructure/     # Repository tests
```

## Product workflow

```mermaid
sequenceDiagram
    actor Operator
    participant Entry as Main
    participant Service as ProductService
    participant Product as Product
    participant Repo as ProductRepository
    Operator->>Entry: Run inventory workflow
    Entry->>Service: Register / adjust / query product
    Service->>Product: Apply stock rules
    Service->>Repo: Save or retrieve product
    Repo-->>Service: Product or result
    Service-->>Entry: Use case result
    Entry-->>Operator: Console output
```

## Engineering direction

The design favors explicit domain behavior and replaceable infrastructure. Product invariants stay with `Product`; application use cases depend on the repository interface; persistence is provided by an adapter. This gives the project a small, testable base for future changes without committing to infrastructure before it has a concrete role.

### Planned evolution

```mermaid
flowchart LR
    A[Inventory domain<br/>current] --> B[REST API<br/>OpenAPI and Postman]
    B --> C[PostgreSQL<br/>transactions and RLS]
    C --> D[Authentication<br/>and authorization]
    D --> E[Dockerized runtime]
    E --> F[Redis, Kafka<br/>and service boundaries]
    F --> G[Email and WhatsApp<br/>notifications]
    G --> H[Desktop interface<br/>then mobile evaluation]
```

Planned technologies include relational and document databases, caching, event streaming, containerization, API documentation, and desktop or mobile clients. They are roadmap items; the diagram does not represent current integrations. Additional Java versions (8, 11, and 25) may be evaluated in isolated exercises or compatible modules while Java 17 remains the baseline for the current project.

## Contribution workflow

The repository uses a lightweight GitFlow convention:

- `main` contains stable, reviewed snapshots.
- `develop` is the integration branch.
- `feature/<short-topic>` branches contain focused changes and merge into `develop` through a Pull Request.
- `release/<version>` and `hotfix/<short-topic>` are reserved for release preparation and urgent fixes.

For subsequent changes:

```bash
git switch develop
git pull
git switch -c feature/product-validation
# make a focused change and run the relevant checks
git add .
git commit -m "feat: validate product inventory"
git push -u origin feature/product-validation
```

Use concise commit prefixes such as `feat:`, `fix:`, `test:`, `docs:`, and `refactor:`. Keep credentials and machine-specific IDE files out of version control.

## License

No license has been selected yet. Until one is added, all rights are reserved by the project owner.

---

## Versión en español

### Descripción

Texaco Station Manager es una aplicación compacta de inventario para operaciones de estaciones de servicio. Su primera versión establece el dominio de productos y existencias con responsabilidades separadas y un adaptador en memoria, lo que permite ejecutar y verificar el núcleo de forma sencilla.

El proyecto está preparado para evolucionar hacia una plataforma de servicios para estaciones de servicio. El alcance actual se concentra en inventario; la hoja de ruta presenta capacidades futuras sin afirmar que ya estén implementadas.

### Funcionalidades actuales

- Registrar, listar, consultar y eliminar productos.
- Aumentar y reducir existencias validando cantidades y disponibilidad.
- Identificar productos cuyo stock está en el mínimo configurado o por debajo.
- Ejecutar pruebas unitarias del modelo de dominio y del repositorio en memoria.
- Probar los casos de uso de `ProductService` con dependencias simuladas mediante Mockito.

### Tecnologías actuales

| Área | Implementación actual |
| --- | --- |
| Lenguaje | Java 17 |
| Construcción | Proyecto Maven multimódulo |
| Pruebas y cobertura | JUnit Jupiter 5, Mockito 5 y JaCoCo |
| Persistencia de la aplicación | Repositorio en memoria |
| Infraestructura local | PostgreSQL 17 con Docker Compose |
| Entrada | Aplicación de consola Java |

### Requisitos y ejecución

Se requiere JDK 17 y Apache Maven. IntelliJ IDEA y SDKMAN son opcionales. El archivo `.sdkmanrc` selecciona la distribución Java 17 del proyecto cuando la integración automática de SDKMAN está habilitada y esa versión ya está instalada.

```bash
mvn clean verify
```

La fase `verify` ejecuta las pruebas unitarias, genera los informes de JaCoCo y valida una cobertura mínima del 90% de líneas y del 85% de ramas. Los informes HTML, XML y CSV quedan en `station-service/target/site/jacoco/`. La clase de consola `Main` se excluye de los umbrales de cobertura.

Para ejecutar el flujo de ejemplo, abre el proyecto Maven en IntelliJ IDEA y ejecuta `com.texaco.station.Main`. El paquete actual no está configurado como un JAR ejecutable independiente.

### Iniciar PostgreSQL local

La configuración de Compose inicia PostgreSQL 17 para desarrollo local. La aplicación Java todavía usa el repositorio en memoria; aún no se conecta a PostgreSQL.

```bash
cp .env.example .env
docker compose up -d
docker compose ps
```

La base de datos queda expuesta en `127.0.0.1`, con el puerto y las credenciales definidos en `.env`. Cambia la contraseña de ejemplo para tu entorno local antes de iniciar el contenedor. El volumen nombrado `postgres_data` conserva los archivos entre reinicios. Detén el servicio con `docker compose down`; `docker compose down --volumes` también elimina los datos locales de la base de datos.

La arquitectura, el flujo de producto, la estructura del proyecto y la hoja de ruta se muestran en los diagramas de la sección [Overview](#overview). El flujo Git usa `main` para versiones estables, `develop` para integración y ramas `feature/<tema>` para cambios concretos.

Las integraciones con API REST, OpenAPI/Swagger, PostgreSQL, RLS, autenticación, Docker, Redis, Kafka, MongoDB, notificaciones y React Native forman parte de la hoja de ruta y aún no están implementadas.
