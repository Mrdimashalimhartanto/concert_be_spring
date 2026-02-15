# 🎟 Concert Ticketing API

Backend REST API for Concert Ticketing System built with:

- Java 21+
- Spring Boot 3
- Spring Security (JWT)
- PostgreSQL
- Maven
- Swagger (OpenAPI 3)
- Stateless Authentication
- Role-based Authorization

---

# 📌 Overview

Concert Ticketing API is a secure, stateless backend system that supports:

- Concert Management
- Ticket Category Management
- Booking System
- Settlement & Transactions
- JWT-based Authentication
- Role-based Access Control (ADMIN / USER)
- Rate Limiting
- Swagger API Documentation



### Package Structure


---

# 🔐 Authentication & Authorization

### Authentication
- JWT-based authentication
- Stateless (no session)
- Access token generated on login

### Roles
- `ADMIN`
- `USER`

### Role Permissions

| Endpoint | Role |
|----------|------|
| POST /api/v1/auth/login | Public |
| GET /api/v1/concerts | Public |
| POST /api/v1/concerts | ADMIN |
| PUT /api/v1/concerts | ADMIN |
| DELETE /api/v1/concerts | ADMIN |
| POST /api/v1/bookings | USER |
| POST /api/v1/bookings/{id}/cancel | USER |
| GET /api/v1/bookings | USER / ADMIN |
| /api/v1/transactions | ADMIN |
| /api/v1/settlements | ADMIN |

---

# 🚀 Getting Started

## 1️⃣ Prerequisites

- Java 21+
- Maven
- PostgreSQL 14+
- Git
---

# 🏗 Architecture Overview

The application follows a layered architecture:
