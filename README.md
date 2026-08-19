# Engine Backend Transaccional

![Java](https://img.shields.io/badge/java-%23ED8B00.svg?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/spring-%236DB33F.svg?style=for-the-badge&logo=spring&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/postgres-%23316192.svg?style=for-the-badge&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/docker-%230db7ed.svg?style=for-the-badge&logo=docker&logoColor=white)

## Contexto de Negocio
Este proyecto implementa el núcleo de un **Motor Transaccional**, responsable de procesar de forma segura y concurrente el movimiento de fondos entre cuentas. En escenarios financieros, e-commerce o billeteras virtuales, la integridad de los datos es crítica. Por ello, este sistema garantiza:
- **Consistencia ACID**: Mediante el uso de transacciones de base de datos.
- **Validaciones de Dominio Claras**: Evitando operaciones en cuentas sin fondos o con discrepancia de monedas.
- **Trazabilidad**: Utilizando Correlation IDs y Logs estructurados, permitiendo rastrear el flujo de una petición a lo largo de todos los componentes del sistema.
- **Manejo Estandarizado de Errores**: Según el estándar [RFC 7807](https://datatracker.ietf.org/doc/html/rfc7807) (Problem Details for HTTP APIs).

## Arquitectura

El proyecto está diseñado bajo los principios de **Arquitectura Hexagonal** (Ports and Adapters), aislando la lógica de negocio (Dominio) de los detalles técnicos (Infraestructura y Aplicación).

```mermaid
graph TD
    subgraph Infrastructure Layer
        REST[REST Controllers]
        DB[JPA Repositories]
        SEC[Security JWT]
    end

    subgraph Application Layer
        SVC[Transaction Service]
        DTO[DTOs]
    end

    subgraph Domain Layer
        ENT[Entities: Account, Transaction]
        REP[Repository Interfaces]
        EXC[Domain Exceptions]
    end

    REST -->|Uses| SVC
    SVC -->|Uses| DTO
    SVC -->|Implements Use Cases| ENT
    SVC -->|Uses| REP
    DB -.->|Implements| REP
```

## Stack Tecnológico
- **Java 17** & **Spring Boot 3**
- **Spring Security (JWT)**
- **Spring Data JPA** & **PostgreSQL**
- **Docker & Docker Compose**
- **JUnit 5, Mockito & Testcontainers**
- **Swagger/OpenAPI** para documentación.

## Cómo Ejecutar (Local)

1. **Levantar base de datos y correr migraciones (Seeding):**
   ```bash
   docker-compose up -d postgres
   ```
   *Esto inicializará una base de datos PostgreSQL con tablas y datos de prueba (`init.sql`).*

2. **Ejecutar la aplicación:**
   ```bash
   ./mvnw spring-boot:run
   ```
   *La aplicación correrá en el puerto `8080`.*

3. **Ejecutar pruebas (Unitarias e Integración con Testcontainers):**
   ```bash
   ./mvnw clean verify
   ```

## Documentación y Endpoints Útiles

- **Health Check**: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)
- **Swagger UI**: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- **Colección de Postman**: Se incluye el archivo `transactional-engine.postman_collection.json` en la raíz del proyecto. Impórtalo en Postman para probar la API rápidamente.

## Buenas Prácticas y CI/CD
- **Conventional Commits**: El historial de este repositorio debe seguir convenciones como `feat:`, `fix:`, y `refactor:`.
- **Global Exception Handling**: Todos los errores de dominio o validación son atrapados globalmente y retornados en formato JSON estandarizado.
- **GitHub Actions**: Pipeline configurado en `.github/workflows/ci.yml` para ejecutar el linter (Maven build), pruebas unitarias/integración, y escaneo de vulnerabilidades mediante **Trivy**.
