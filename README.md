# Enterprise E-Commerce Microservices

A Java 21 / Spring Boot 3.4 microservices starter project with four independently runnable services:
- **auth-service** — registration, login and user lookup (demo password hashing with BCrypt)
- **product-service** — product catalog CRUD
- **inventory-service** — stock lookup and stock adjustment
- **order-service** — order creation and retrieval; checks product and inventory services

## Requirements
- JDK 21+
- Maven 3.9+
- Docker Desktop / Docker Engine (optional)

## Run locally
Open four terminals from the project root and run:

```bash
mvn -f auth-service/pom.xml spring-boot:run
mvn -f product-service/pom.xml spring-boot:run
mvn -f inventory-service/pom.xml spring-boot:run
mvn -f order-service/pom.xml spring-boot:run
```

Ports: auth 8081, product 8082, inventory 8083, order 8084.
Each service uses an isolated file-backed H2 database under its own `./data` directory.
H2 console is enabled for local development only.

## Build all services
```bash
mvn -f auth-service/pom.xml clean package
mvn -f product-service/pom.xml clean package
mvn -f inventory-service/pom.xml clean package
mvn -f order-service/pom.xml clean package
```

## Docker Compose
```bash
docker compose up --build
```
The compose file builds all four services. Data is ephemeral inside containers unless you add volumes.

## Sample API calls
```bash
# Create a user
curl -X POST http://localhost:8081/api/auth/register -H "Content-Type: application/json" \
  -d '{"name":"Tanweer","email":"tanweer@example.com","password":"ChangeMe123!"}'

# Add a product
curl -X POST http://localhost:8082/api/products -H "Content-Type: application/json" \
  -d '{"name":"Laptop","description":"Business laptop","price":65000,"active":true}'

# Add inventory (use product id returned above)
curl -X POST http://localhost:8083/api/inventory -H "Content-Type: application/json" \
  -d '{"productId":1,"availableQuantity":10}'

# Place an order
curl -X POST http://localhost:8084/api/orders -H "Content-Type: application/json" \
  -d '{"productId":1,"quantity":2,"customerEmail":"tanweer@example.com"}'
```

## API documentation
Each service exposes Swagger UI at `/swagger-ui.html` and OpenAPI JSON at `/v3/api-docs`.

## Important production hardening
This is a runnable learning/reference baseline, not a production-certified commerce platform. Before production:
- Replace H2 with managed PostgreSQL/MySQL and configure migrations (Flyway/Liquibase).
- Add a proper API gateway, service discovery, centralized configuration and distributed tracing.
- Secure all APIs with OAuth2/OIDC/JWT validation, refresh-token rotation, rate limiting and secrets management.
- Integrate a payment provider using hosted/tokenized payment flows; never store raw card data.
- Add idempotency keys, transactional outbox, retries/circuit breakers and message broker for order workflows.
- Add integration/contract/load tests, CI quality gates, TLS, backups and alerting.
