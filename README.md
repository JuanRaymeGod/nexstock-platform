# NexStock Platform

Plataforma empresarial de inventario basada en microservicios.

## Estado del proyecto

- Infraestructura PostgreSQL con Docker Compose.
- `catalog-service`: implementado con CRUD de productos y categorías, validaciones, paginación, filtros, Flyway y manejo global de errores.
- `auth-service`, `inventory-service`, `supplier-service` y `api-gateway`: directorios preparados; pendientes de implementación.
- Frontend React + TypeScript: directorio preparado; pendiente de implementación.

## Stack de esta versión

- Java 21
- Spring Boot 3.5.7
- Maven
- PostgreSQL 17
- Spring Data JPA
- Flyway
- Jakarta Validation
- Spring Boot Actuator
- JUnit 5 / Mockito

> Nota de compatibilidad: este ZIP usa Spring Boot 3.5.7 para ofrecer una base reproducible con las dependencias y APIs mostradas en la guía. Si tus proyectos locales fueron generados con Spring Boot 4.x, no mezcles sus `pom.xml` con este proyecto: usa íntegramente la versión de este ZIP o adapta todos los starters y dependencias de forma coordinada.

## Requisitos

- JDK 21
- Maven 3.9+
- Docker Desktop con Docker Compose
- Postman o curl (opcional)

## Inicio rápido

1. Copia `.env.example` a `.env`.
2. Cambia `POSTGRES_PASSWORD` por una contraseña local.
3. En la raíz ejecuta:

   ```bash
   docker compose up -d
   docker compose ps
   ```

4. Entra a PostgreSQL:

   ```bash
   docker exec -it nexstock-postgres psql -U nexstock -d nexstock_catalog
   ```

5. Desde `backend/catalog-service`, configura la variable de entorno `POSTGRES_PASSWORD` y ejecuta:

   **PowerShell**
   ```powershell
   $env:POSTGRES_PASSWORD="tu_clave_local"
   ./mvnw.cmd spring-boot:run
   ```

   **Linux/macOS**
   ```bash
   export POSTGRES_PASSWORD="tu_clave_local"
   ./mvnw spring-boot:run
   ```

   Si no incluiste Maven Wrapper, puedes usar `mvn spring-boot:run`.

6. Comprueba el estado:

   `http://localhost:8082/actuator/health`

## Endpoints de Catalog Service

### Categorías

- `GET /api/v1/categories`
- `GET /api/v1/categories/{id}`
- `POST /api/v1/categories`
- `PUT /api/v1/categories/{id}`
- `PATCH /api/v1/categories/{id}/deactivate`

### Productos

- `GET /api/v1/products?page=0&size=10&sort=name,asc`
- `GET /api/v1/products?search=teclado&categoryId=<uuid>&active=true`
- `GET /api/v1/products/{id}`
- `POST /api/v1/products`
- `PUT /api/v1/products/{id}`
- `PATCH /api/v1/products/{id}/deactivate`

## Ejemplo: crear una categoría

```json
{
  "name": "Tecnología",
  "description": "Productos tecnológicos"
}
```

## Ejemplo: crear un producto

Primero crea una categoría y copia el UUID de la respuesta.

```json
{
  "sku": "TEC-001",
  "name": "Teclado mecánico",
  "description": "Teclado mecánico RGB",
  "purchasePrice": 120.00,
  "salePrice": 180.00,
  "categoryId": "UUID-DE-LA-CATEGORIA"
}
```

## Decisiones de arquitectura

- Cada servicio es propietario de sus datos.
- No se crean claves foráneas entre bases de datos de microservicios.
- `productId` en Inventory Service será un UUID externo, no una FK a Catalog.
- El stock se modifica mediante movimientos, nunca mediante un CRUD directo.
- La desactivación es lógica para conservar trazabilidad.
- Flyway administra el esquema; Hibernate usa `ddl-auto: validate`.

## Estructura

```text
nexstock-platform/
├── backend/
│   ├── api-gateway/
│   ├── auth-service/
│   ├── catalog-service/
│   ├── inventory-service/
│   └── supplier-service/
├── frontend/nexstock-web/
├── infrastructure/postgres/init/
├── docs/
├── docker-compose.yml
└── README.md
```

## Próximas etapas

1. Completar pruebas de integración y documentación OpenAPI.
2. Implementar Inventory Service con operaciones transaccionales.
3. Implementar Supplier Service.
4. Implementar Auth Service y JWT.
5. Configurar API Gateway y seguridad de rutas.
6. Construir frontend React + TypeScript.
7. Añadir observabilidad, mensajería y despliegue.
