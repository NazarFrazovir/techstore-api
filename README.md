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