# inventory-service — GameHub Store

Microservicio de control de stock por bodega e historial de movimientos.

## Integrantes del equipo
- [Tu nombre] — inventory-service, order-service, payment-service

## Tecnologías
- Java 17 · Spring Boot 3.2.5 · MySQL · Flyway · Lombok

## Endpoints
| Método | URL | Descripción |
|--------|-----|-------------|
| GET | /inventory | Listar todo el inventario |
| GET | /inventory/{productId} | Stock por producto |
| GET | /inventory/bajo-stock | Productos con stock bajo mínimo |
| GET | /inventory/historial/{inventoryId} | Historial de movimientos |
| POST | /inventory/entrada | Registrar entrada de stock |
| POST | /inventory/salida | Registrar salida de stock |

## Cómo ejecutar
1. Crear la base de datos: `CREATE DATABASE inventory_db;`
2. Editar `application.properties` con tu usuario/contraseña de MySQL
3. Ejecutar: `mvn spring-boot:run`
4. Puerto: **8083**
