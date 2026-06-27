# TechStore API

REST backend for an online electronics store (laptops, smartphones, audio, accessories).

## Stack

- Java 21
- Spring Boot 4
- Maven
- H2 (dev) / PostgreSQL (prod, phase 5)
- Flyway (phase 1+)

## Requirements

- JDK 21+
- Git

Maven Wrapper is included — no global Maven install required.

## Run locally

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

Health check: [http://localhost:8081/api/v1/health](http://localhost:8081/api/v1/health)

Swagger UI: [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html)

## API (phase 1)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/categories` | List product categories |
| GET | `/api/v1/products` | List products (`?category=laptops&brand=Apple&page=0&size=20`) |
| GET | `/api/v1/products/{id}` | Get product by id |
| POST | `/api/v1/products` | Create product |
| PUT | `/api/v1/products/{id}` | Update product |
| DELETE | `/api/v1/products/{id}` | Delete product |

## API (phase 2)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/carts/{userId}/items` | Add product to cart |
| GET | `/api/v1/carts/{userId}` | Get cart |
| DELETE | `/api/v1/carts/{userId}/items/{productId}` | Remove item from cart |
| POST | `/api/v1/orders` | Checkout cart (`{"userId": 1}`) |
| GET | `/api/v1/orders/{id}` | Get order by id |
| GET | `/api/v1/orders?userId=1` | List user orders |
| PATCH | `/api/v1/orders/{id}/status` | Update order status |

Order statuses: `PENDING` → `PAID` → `SHIPPED` → `DELIVERED`, or `CANCELLED` (restores stock).

## Git branches

| Branch | Purpose |
|--------|---------|
| `main` | Stable releases |
| `dev` | Integration branch |
| `feature/*` | Feature work |

## Project phases

1. **Phase 0** — Bootstrap, health endpoint
2. **Phase 1** — Products & categories CRUD
3. **Phase 2** — Cart & orders
4. **Phase 3** — JWT authentication
5. **Phase 4** — Tests
6. **Phase 5** — Docker, PostgreSQL, CI