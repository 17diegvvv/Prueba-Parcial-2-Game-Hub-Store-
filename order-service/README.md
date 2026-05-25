# order-service — GameHub Store

Microservicio orquestador de órdenes de compra. Verifica stock con inventory-service.

## Tecnologías
- Java 17 · Spring Boot 3.2.5 · MySQL · Flyway · Feign Client · Lombok

## Endpoints
| Método | URL | Descripción |
|--------|-----|-------------|
| GET | /orders | Listar todas las órdenes |
| GET | /orders/{id} | Obtener orden por ID |
| GET | /orders/user/{userId} | Órdenes por usuario |
| POST | /orders | Crear nueva orden |
| PUT | /orders/{id}/cancelar | Cancelar orden PENDIENTE |
| PUT | /orders/{id}/status | Actualizar estado (usado por payment-service) |

## Dependencias externas
- inventory-service en `http://localhost:8083`
- product-service en `http://localhost:8082`

## Cómo ejecutar
1. `CREATE DATABASE order_db;`
2. Levantar inventory-service primero
3. `mvn spring-boot:run` — Puerto: **8084**
