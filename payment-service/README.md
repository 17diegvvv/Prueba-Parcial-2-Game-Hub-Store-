# payment-service — GameHub Store

Microservicio de procesamiento simulado de transacciones de pago.

## Tecnologías
- Java 17 · Spring Boot 3.2.5 · MySQL · Flyway · Feign Client · Lombok

## Endpoints
| Método | URL | Descripción |
|--------|-----|-------------|
| GET | /payments | Listar todos los pagos |
| GET | /payments/{id} | Obtener pago por ID |
| GET | /payments/order/{orderId} | Pago por orden |
| POST | /payments | Crear pago (genera referencia UUID) |
| PUT | /payments/{id}/confirmar | Aprobar pago |
| PUT | /payments/{id}/rechazar | Rechazar pago |

## Dependencias externas
- order-service en `http://localhost:8084`

## Cómo ejecutar
1. `CREATE DATABASE payment_db;`
2. Levantar order-service primero
3. `mvn spring-boot:run` — Puerto: **8085**
