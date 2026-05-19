# Payment Order Monolith — Overview

**Stack:** Java 17 · Spring Boot · Spring Data JPA · PostgreSQL · Lombok · Maven

---

## Modules

| Module | Responsibility |
|---|---|
| `common` | Shared utilities — `ApiResponse<T>`, `GlobalExceptionHandler`, custom exceptions, `DateUtil` |
| `order` | Full order lifecycle — create, query, cancel. Owns `orders` table |
| `payment` | Payment processing — initiate, confirm, fail. Owns `payments` table |
| `notification` | Audit log of all notifications triggered by order/payment events. Owns `notifications` table |

---

## Layered Structure (same in every module)

```
Controller  →  Service (interface + impl)  →  Repository  →  Entity
                     ↕
                    DTO  (Request validated with @Valid, Response never exposes @Entity)
```

---

## REST Endpoints

| Method | Path | Action |
|---|---|---|
| POST | `/api/v1/orders` | Create order |
| GET | `/api/v1/orders/{id}` | Get order by ID |
| GET | `/api/v1/orders/reference/{ref}` | Get order by reference |
| GET | `/api/v1/orders/customer/{email}` | Orders by customer |
| PATCH | `/api/v1/orders/{id}/cancel` | Cancel order |
| POST | `/api/v1/payments` | Initiate payment |
| GET | `/api/v1/payments/{id}` | Get payment by ID |
| GET | `/api/v1/payments/order/{orderId}` | Payments for an order |
| PATCH | `/api/v1/payments/{id}/confirm` | Confirm payment with transaction ID |
| PATCH | `/api/v1/payments/{id}/fail` | Mark payment as failed |

---

## Key Design Decisions

- **Loose coupling** — `payment` stores `orderId: Long`, not `@ManyToOne Order`. Modules never import each other's entities.
- **Uniform responses** — every endpoint returns `ApiResponse<T>` with `success`, `message`, `data`, `timestamp`.
- **Centralised error handling** — `GlobalExceptionHandler` maps all exceptions to consistent HTTP responses.
- **Notification as audit log** — notifications are persisted to DB; a real email/SMS provider can be plugged in to `NotificationServiceImpl`.

---

## Database Tables

| Table | Key Columns |
|---|---|
| `orders` | `id`, `order_reference` (UK), `customer_email`, `total_amount`, `status` |
| `payments` | `id`, `payment_reference` (UK), `order_id`, `amount`, `payment_method`, `status`, `transaction_id` |
| `notifications` | `id`, `recipient_email`, `type`, `order_id`, `payment_id`, `sent`, `sent_at` |

---

## Application Architecture Map

```
         +---------------------------+
         |          CLIENT           |
         |  Browser / Mobile / API   |
         +---------------------------+
                      |
               HTTP REST / JSON
                      |
         +---------------------------+
         |   SPRING BOOT  :8080      |
         |                           |
         |   +-------------------+   |
         |   |      common       |   |
         |   | - GlobalExHandler |   |
         |   | - ApiResponse<T>  |   |
         |   | - DateUtil        |   |
         |   +-------------------+   |
         |       /           \       |
         |      /             \      |
         | +-------+     +---------+ |
         | | order |     | payment | |
         | |-------|     |---------| |
         | | Ctrl  |     | Ctrl    | |
         | | Svc   |     | Svc     | |
         | | Repo  |     | Repo    | |
         | | Entity|     | Entity  | |
         | +-------+     +---------+ |
         |      \             /      |
         |    triggers   triggers    |
         |        \       /          |
         |     +------------+        |
         |     |notification|        |
         |     |------------|        |
         |     | Service    |        |
         |     | Repository |        |
         |     | Entity     |        |
         |     +------------+        |
         +---------------------------+
              |       |       |
             JPA     JPA     JPA
              |       |       |
         +--------+--------+---------------+
         | orders | payments| notifications |
         +--------+--------+---------------+
                    PostgreSQL :5432
```

---

## Status Values

**Order:** `PENDING` → `CONFIRMED` → `PROCESSING` → `COMPLETED` / `CANCELLED` / `FAILED`

**Payment:** `INITIATED` → `PENDING` → `SUCCESS` / `FAILED` / `REFUNDED`

