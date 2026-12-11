# NexStock — Inventory Service

Microservicio de almacenes, existencias y movimientos de inventario.

## Requisitos

- Java 21
- Maven 3.9+
- Docker Desktop con el contenedor PostgreSQL de NexStock en ejecución
- Base de datos `nexstock_inventory` creada por `infrastructure/postgres/init/01-create-databases.sql`

## Configuración

El servicio utiliza estas variables de entorno:

| Variable | Valor predeterminado |
|---|---|
| `POSTGRES_USER` | `nexstock` |
| `POSTGRES_PASSWORD` | Sin valor predeterminado; obligatoria |
| `INVENTORY_DB_URL` | `jdbc:postgresql://localhost:5432/nexstock_inventory` |
| `SERVER_PORT` | `8083` |
| `CATALOG_VALIDATION_ENABLED` | `false` |
| `CATALOG_SERVICE_URL` | `http://localhost:8082` |
| `CATALOG_PRODUCT_PATH` | `/api/v1/products/{productId}` |

En CMD de Windows, antes de iniciar el servicio, define la contraseña en esa misma ventana:

```cmd
set POSTGRES_PASSWORD=TU_CONTRASEÑA_REAL
set POSTGRES_USER=nexstock
```

No guardes contraseñas reales en el repositorio.

## Ejecutar

Desde la carpeta `backend/inventory-service`:

```cmd
mvn clean test
mvn spring-boot:run
```

El servicio queda disponible en `http://localhost:8083`.
Salud: `http://localhost:8083/actuator/health`.

Flyway crea las tablas al iniciar por primera vez. Hibernate usa `ddl-auto: validate`, por lo que no crea ni altera el esquema.

## API

Todos los endpoints usan el prefijo `/api/v1`.

### Almacenes

- `POST /warehouses` — crear almacén.
- `GET /warehouses` — listar almacenes.
- `GET /warehouses/{id}` — consultar almacén.
- `PUT /warehouses/{id}` — actualizar almacén.
- `DELETE /warehouses/{id}` — desactivar (no elimina físicamente).

Ejemplo de creación:

```json
{
  "name": "Almacén principal",
  "address": "Ica, Perú"
}
```

### Existencias y movimientos

- `POST /inventory/entries` — registrar entrada.
- `POST /inventory/exits` — registrar salida.
- `POST /inventory/transfers` — transferir entre almacenes.
- `GET /inventory/stock?warehouseId={uuid}&productId={uuid}` — existencia puntual.
- `GET /inventory/warehouses/{warehouseId}/stock` — existencias del almacén.
- `GET /inventory/products/{productId}/stock` — existencias del producto en todos los almacenes.
- `GET /inventory/movements` — últimos 100 movimientos.
- `GET /inventory/movements?warehouseId={uuid}` — movimientos por almacén.
- `GET /inventory/movements?productId={uuid}` — movimientos por producto.

Entrada/salida:

```json
{
  "warehouseId": "UUID_DEL_ALMACEN",
  "productId": "UUID_DEL_PRODUCTO",
  "quantity": 10,
  "description": "Compra de mercadería"
}
```

Transferencia:

```json
{
  "sourceWarehouseId": "UUID_ALMACEN_ORIGEN",
  "destinationWarehouseId": "UUID_ALMACEN_DESTINO",
  "productId": "UUID_DEL_PRODUCTO",
  "quantity": 3,
  "description": "Reposición entre almacenes"
}
```

## Reglas de negocio implementadas

- El stock se controla por combinación almacén + producto.
- No se permiten cantidades cero o negativas.
- No se permiten salidas ni transferencias superiores al stock disponible.
- Una transferencia actualiza ambos almacenes y registra dos movimientos dentro de una transacción.
- Se bloquean filas de stock durante las operaciones críticas y se utiliza `@Version` como control adicional de concurrencia.
- Los almacenes se desactivan de forma lógica y no pueden desactivarse si mantienen stock positivo.
- No existe una FK SQL hacia productos: Catalog Service es propietario de esos datos y cada producto se referencia por UUID.

## Integración con Catalog Service

La validación remota de productos está desactivada por defecto porque debe confirmarse el endpoint exacto de consulta de productos de la versión instalada de Catalog Service.

Cuando se confirme que el endpoint es `GET /api/v1/products/{productId}`, se puede activar con:

```cmd
set CATALOG_VALIDATION_ENABLED=true
```

Si Catalog usa otra ruta, configura `CATALOG_PRODUCT_PATH` antes de iniciar Inventory Service. No actives esta opción hasta comprobar la ruta y que Catalog Service esté disponible.

## Pruebas y estado

El proyecto incluye una prueba de carga del contexto Spring. Antes de considerarlo listo para producción, deben añadirse y ejecutarse pruebas de integración de entradas, salidas, transferencias, concurrencia y persistencia contra PostgreSQL. También deben configurarse autenticación/autorización y observabilidad centralizada al integrarlo con el resto de NexStock.
