# Payment Order Monolith

A clean, layered Spring Boot monolithic application for managing orders and payments with notifications. Built with modern Java practices and production-ready architecture.

## Quick Overview

```
CLIENT (HTTP/REST)
        ↓
SPRING BOOT APPLICATION
    ├── common (shared utilities & exceptions)
    ├── order (order management)
    ├── payment (payment processing)
    └── notification (event notifications)
        ↓
PostgreSQL Database
```

---

## 🛠 Tech Stack

| Component | Version |
|---|---|
| **Java** | 17+ |
| **Spring Boot** | 3.x |
| **Database** | PostgreSQL 16 |
| **Build Tool** | Maven |
| **ORM** | Spring Data JPA / Hibernate |
| **Server** | Tomcat (embedded) |
| **Validation** | Jakarta Bean Validation |

**Key Libraries:**
- Lombok (boilerplate reduction)
- PostgreSQL Driver
- Spring Web, Spring Data JPA

---

## 📦 Project Structure

```
src/main/java/com/akitha/paymentordermonolith/
│
├── common/                          # Cross-cutting concerns
│   ├── exception/                   # Custom exception handlers
│   ├── response/                    # Unified API response wrapper
│   └── util/                        # Helper utilities
│
├── order/                           # Order module
│   ├── controller/                  # REST endpoints
│   ├── service/                     # Business logic
│   ├── repository/                  # Database access
│   ├── entity/                      # JPA entities
│   └── dto/                         # Data transfer objects
│
├── payment/                         # Payment module
│   ├── controller/                  # REST endpoints
│   ├── service/                     # Business logic
│   ├── repository/                  # Database access
│   ├── entity/                      # JPA entities
│   └── dto/                         # Data transfer objects
│
└── notification/                    # Notification module
    ├── service/                     # Event handling & persistence
    ├── entity/                      # Notification audit log
    └── dto/                         # Event objects
```

---

## 🚀 Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- PostgreSQL 14+
- Docker & Docker Compose (optional)

### Setup & Run

#### 1. **Start PostgreSQL**

```bash
# Using Docker Compose
docker compose -f docker-compose.postgres.yml up -d

# Or start PostgreSQL manually
# Ensure it's running on localhost:5432
```

#### 2. **Build the Project**

```bash
mvn clean install
```

#### 3. **Run the Application**

```bash
mvn spring-boot:run
```

The app will start on `http://localhost:8080`

#### 4. **Verify It's Running**

```bash
curl http://localhost:8080/actuator/health
```

Expected response:
```json
{"status":"UP"}
```

---

## 📡 REST API Endpoints

### Order Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/orders` | Create new order |
| `GET` | `/api/v1/orders/{id}` | Get order by ID |
| `GET` | `/api/v1/orders/reference/{ref}` | Get order by reference |
| `GET` | `/api/v1/orders/customer/{email}` | Get orders by customer email |
| `PATCH` | `/api/v1/orders/{id}/cancel` | Cancel an order |

### Payment Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/payments` | Initiate payment |
| `GET` | `/api/v1/payments/{id}` | Get payment by ID |
| `GET` | `/api/v1/payments/order/{orderId}` | Get payments for an order |
| `PATCH` | `/api/v1/payments/{id}/confirm` | Confirm payment with transaction ID |
| `PATCH` | `/api/v1/payments/{id}/fail` | Mark payment as failed |

---

## 📋 API Request/Response Examples

### Create Order

**Request:**
```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "John Doe",
    "customerEmail": "john@example.com",
    "amount": 99.99,
    "description": "Product order"
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Order created successfully",
  "data": {
    "id": 1,
    "reference": "ORD-123456",
    "status": "PENDING",
    "createdAt": "2026-05-19T10:30:00Z"
  },
  "timestamp": "2026-05-19T10:30:00Z"
}
```

### Initiate Payment

**Request:**
```bash
curl -X POST http://localhost:8080/api/v1/payments \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 1,
    "amount": 99.99,
    "paymentMethod": "CREDIT_CARD"
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Payment initiated",
  "data": {
    "id": 1,
    "orderId": 1,
    "status": "PENDING",
    "amount": 99.99,
    "createdAt": "2026-05-19T10:31:00Z"
  },
  "timestamp": "2026-05-19T10:31:00Z"
}
```

---

## 🗄 Database Schema

### `orders` Table
| Column | Type | Notes |
|---|---|---|
| `id` | BIGINT | Primary Key |
| `reference` | VARCHAR(50) | Unique order reference |
| `customer_name` | VARCHAR(255) | Customer name |
| `customer_email` | VARCHAR(255) | Customer email |
| `amount` | DECIMAL(19,2) | Order amount |
| `status` | VARCHAR(20) | PENDING, CONFIRMED, COMPLETED, CANCELLED |
| `description` | TEXT | Order description |
| `created_at` | TIMESTAMP | Creation timestamp |
| `updated_at` | TIMESTAMP | Last update timestamp |

### `payments` Table
| Column | Type | Notes |
|---|---|---|
| `id` | BIGINT | Primary Key |
| `order_id` | BIGINT | Foreign Key to orders |
| `amount` | DECIMAL(19,2) | Payment amount |
| `status` | VARCHAR(20) | PENDING, CONFIRMED, FAILED |
| `method` | VARCHAR(20) | CREDIT_CARD, DEBIT_CARD, UPI, etc. |
| `transaction_id` | VARCHAR(100) | External transaction ID |
| `created_at` | TIMESTAMP | Creation timestamp |
| `updated_at` | TIMESTAMP | Last update timestamp |

### `notifications` Table
| Column | Type | Notes |
|---|---|---|
| `id` | BIGINT | Primary Key |
| `type` | VARCHAR(20) | ORDER_CREATED, PAYMENT_CONFIRMED, etc. |
| `recipient` | VARCHAR(255) | Email/recipient address |
| `subject` | VARCHAR(255) | Notification subject |
| `message` | TEXT | Notification message |
| `sent_at` | TIMESTAMP | When notification was sent |

---

## 🏗 Architecture Decisions

### ✅ Loose Coupling
- Payment stores `orderId` (a plain Long), not an entity reference
- Modules are independent and testable
- New modules can be added without modifying existing code

### ✅ Layered Architecture
- **Controllers** — Handle HTTP requests & responses
- **Services** — Contain business logic & validation
- **Repositories** — Handle database access
- **Entities** — JPA mapped domain objects
- **DTOs** — API contracts (never expose entities directly)

### ✅ Uniform Error Handling
- `GlobalExceptionHandler` catches all exceptions
- Consistent `ApiResponse<T>` format for all responses
- Validation errors include field-level details

### ✅ Common Module
- Shared utilities, exceptions, and responses
- Used by all other modules
- Zero dependencies on domain modules

---

## 🧪 Testing

Run unit tests:
```bash
mvn test
```

Run with coverage:
```bash
mvn test jacoco:report
```

---

## 📝 Configuration

Edit `src/main/resources/application.properties`:

```properties
# Server
server.port=8080
server.servlet.context-path=/

# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/payment_order_db
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.jpa.hibernate.ddl-auto=update
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect

# Logging
logging.level.root=INFO
logging.level.com.akitha=DEBUG

# Actuator
management.endpoints.web.exposure.include=health,info
```

---

## 📚 Documentation

See `docs/` directory for:
- **OVERVIEW.md** — High-level system architecture and design
- **postgresql-docker.md** — PostgreSQL Docker setup guide

---

## 🔄 Development Workflow

1. **Create a feature branch:**
   ```bash
   git checkout -b feature/new-feature
   ```

2. **Make changes and commit:**
   ```bash
   git add .
   git commit -m "feat: add new feature"
   ```

3. **Push and create a pull request:**
   ```bash
   git push origin feature/new-feature
   ```

---

## 🤝 Contributing

1. Fork the repository
2. Create your feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

---

## 📄 License

This project is open source and available under the MIT License.

---

## 📧 Contact

**Author:** Akitha  
**Email:** akithamanujaya@gmail.com  
**GitHub:** https://github.com/Akitha

---

## 🎯 Future Enhancements

- [ ] Add REST API documentation (Swagger/OpenAPI)
- [ ] Implement authentication & authorization
- [ ] Add caching layer (Redis)
- [ ] Setup CI/CD pipeline
- [ ] Add comprehensive unit & integration tests
- [ ] Implement event streaming (Kafka)
- [ ] Add API rate limiting
- [ ] Setup monitoring & logging (ELK Stack)
- [ ] Database migrations (Flyway/Liquibase)
- [ ] Add API versioning strategy

---

**Happy coding! 🚀**

