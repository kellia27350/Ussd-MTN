# MTN USSD *140# — Microservices System

A complete rebuild of the *140# USSD system using **3 independent microservices**.

---

## Architecture Overview

```
User dials *140#
       │
       ▼
┌──────────────────┐       ┌──────────────────┐
│   USSD SERVICE   │──────▶│ PAYMENT SERVICE  │
│   port: 8082     │       │   port: 8083     │
│                  │       │                  │
│ • *140# menu     │       │ • Process payment│
│ • Categories     │       │ • Transaction DB │
│ • Products       │       │ • History        │
└──────────────────┘       └──────────────────┘
         │
         │  (Admin logs in first)
         ▼
┌──────────────────┐
│   AUTH SERVICE   │
│   port: 8081     │
│                  │
│ • Register user  │
│ • Login + JWT    │
└──────────────────┘
```

Each service has its **own PostgreSQL database**:
| Service         | Database     | Port |
|----------------|-------------|------|
| auth-service   | `auth_db`   | 8081 |
| ussd-service   | `ussd_db`   | 8082 |
| payment-service| `payment_db`| 8083 |

---

## The *140# Menu Flow

```
User dials *140#
        │
        ▼
Welcome to MTN *140#
─────────────────
1. Airtime
2. Data Bundles
3. Voice Bundles
─────────────────
0. Exit
        │ (user presses 2)
        ▼
Data Bundles
─────────────────
1. 500MB - 500 RWF (7 days)
2. 1GB   - 1000 RWF (30 days)
3. 5GB   - 3500 RWF (30 days)
─────────────────
0. Back
        │ (user presses 2)
        ▼
Confirm Purchase
─────────────────
1GB Data Bundle
Price: 1000 RWF
Valid: 30 days
─────────────────
1. Confirm
2. Cancel
        │ (user presses 1)
        ▼
✅ Success!
1GB Data Bundle has been activated.
Amount: 1000 RWF
Thank you for using MTN *140#!
```

---

## Setup — Before You Start

### 1. Create the 3 databases in PostgreSQL

Open **pgAdmin** or **psql** and run:

```sql
CREATE DATABASE auth_db;
CREATE DATABASE ussd_db;
CREATE DATABASE payment_db;
```

> Tables are created automatically when each service starts (Hibernate does it).

### 2. Check the database password

All 3 services use `postgres` / `123` by default.  
If your password is different, edit each service's `application.properties`:

- `auth-service/src/main/resources/application.properties`
- `ussd-service/src/main/resources/application.properties`
- `payment-service/src/main/resources/application.properties`

Change this line:
```properties
spring.datasource.password=123
```

---

## How to Run

You need **3 terminals** — one per service.

### Terminal 1 — Auth Service
```powershell
cd auth-service
mvn spring-boot:run
```
Starts on **http://localhost:8081**

### Terminal 2 — USSD Service
```powershell
cd ussd-service
mvn spring-boot:run
```
Starts on **http://localhost:8082**

### Terminal 3 — Payment Service
```powershell
cd payment-service
mvn spring-boot:run
```
Starts on **http://localhost:8083**

---

## API Usage Guide

### Step 1: Register an Admin user

```
POST http://localhost:8081/auth/register
Content-Type: application/json

{
  "fullName":    "Admin User",
  "phoneNumber": "+250780000001",
  "email":       "admin@mtn.com",
  "password":    "admin123",
  "role":        "ADMIN"
}
```

Response:
```json
{
  "token":       "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType":   "Bearer",
  "userId":      1,
  "fullName":    "Admin User",
  "phoneNumber": "+250780000001",
  "role":        "ADMIN"
}
```
> **Copy the token** — you need it for the next steps.

---

### Step 2: Create a Category (Admin only)

```
POST http://localhost:8082/categories
Content-Type: application/json
Authorization: Bearer <YOUR_TOKEN_HERE>

{
  "name":         "Data Bundles",
  "description":  "Internet data packages for all needs",
  "displayOrder": 1
}
```

Response:
```json
{
  "id":           1,
  "name":         "Data Bundles",
  "description":  "Internet data packages for all needs",
  "displayOrder": 1,
  "active":       true
}
```

---

### Step 3: Create a Product inside that Category (Admin only)

```
POST http://localhost:8082/products
Content-Type: application/json
Authorization: Bearer <YOUR_TOKEN_HERE>

{
  "name":         "1GB Data Bundle",
  "description":  "1GB valid for 30 days",
  "price":        1000.00,
  "validity":     "30 days",
  "dataSize":     "1GB",
  "categoryId":   1,
  "displayOrder": 1
}
```

---

### Step 4: Simulate the USSD *140# Menu

**First request — user dials *140#:**
```
POST http://localhost:8082/ussd
Content-Type: application/json

{
  "sessionId":   "SESSION-001",
  "phoneNumber": "+250780000005",
  "input":       "",
  "newSession":  true
}
```

Response:
```json
{
  "message": "Welcome to MTN *140#\n─────────────────\n1. Data Bundles\n─────────────────\n0. Exit",
  "continueSession": true
}
```

**User presses 1 (selects Data Bundles):**
```
POST http://localhost:8082/ussd

{
  "sessionId":   "SESSION-001",
  "phoneNumber": "+250780000005",
  "input":       "1",
  "newSession":  false
}
```

**User presses 1 (selects 1GB bundle):**
```json
{ "sessionId": "SESSION-001", "phoneNumber": "+250780000005", "input": "1", "newSession": false }
```

**User presses 1 (confirms purchase):**
```json
{ "sessionId": "SESSION-001", "phoneNumber": "+250780000005", "input": "1", "newSession": false }
```

---

### Step 5: Check Payment History

```
GET http://localhost:8083/payments/history?phoneNumber=+250780000005
```

---

## All Endpoints at a Glance

### Auth Service (port 8081)
| Method | Endpoint         | Access  | Description          |
|--------|-----------------|---------|---------------------|
| POST   | /auth/register  | Public  | Register new user    |
| POST   | /auth/login     | Public  | Login and get token  |
| GET    | /auth/health    | Public  | Health check         |

### USSD Service (port 8082)
| Method | Endpoint           | Access       | Description              |
|--------|-------------------|--------------|--------------------------|
| POST   | /ussd             | Public       | USSD menu interaction    |
| GET    | /categories       | Public       | List active categories   |
| GET    | /categories/all   | Public       | List all categories      |
| POST   | /categories       | ADMIN token  | Create category          |
| PUT    | /categories/{id}  | ADMIN token  | Update category          |
| DELETE | /categories/{id}  | ADMIN token  | Delete category          |
| GET    | /products?categoryId={id} | Public | List products       |
| POST   | /products         | ADMIN token  | Create product           |
| PUT    | /products/{id}    | ADMIN token  | Update product           |
| DELETE | /products/{id}    | ADMIN token  | Delete product           |

### Payment Service (port 8083)
| Method | Endpoint                           | Access | Description          |
|--------|-----------------------------------|--------|---------------------|
| POST   | /payments/process                 | Public | Process a payment    |
| GET    | /payments/history?phoneNumber=... | Public | Payment history      |
| GET    | /payments/{ref}                   | Public | Get one transaction  |
| GET    | /payments/health                  | Public | Health check         |

---

## Project Structure

```
mtn-ussd-140/                     ← root (parent Maven project)
├── pom.xml                        ← parent config, shared dependencies
│
├── auth-service/                  ← Microservice 1
│   ├── pom.xml
│   └── src/main/java/com/mtn/auth/
│       ├── AuthServiceApplication.java
│       ├── controller/AuthController.java
│       ├── service/AuthService.java
│       ├── model/User.java
│       ├── repository/UserRepository.java
│       ├── dto/  (RegisterRequest, LoginRequest, AuthResponse)
│       └── security/ (JwtTokenProvider, SecurityConfig)
│
├── ussd-service/                  ← Microservice 2
│   ├── pom.xml
│   └── src/main/java/com/mtn/ussd/
│       ├── UssdServiceApplication.java
│       ├── controller/ (UssdController, CategoryController, ProductController)
│       ├── service/ (UssdMenuService, CategoryService, ProductService)
│       ├── model/ (Category, Product, UssdSession)
│       ├── repository/ (CategoryRepository, ProductRepository, UssdSessionRepository)
│       ├── dto/ (UssdRequest, UssdResponse, CategoryRequest, ProductRequest)
│       ├── security/ (JwtAuthFilter, SecurityConfig)
│       └── config/WebClientConfig.java
│
└── payment-service/               ← Microservice 3
    ├── pom.xml
    └── src/main/java/com/mtn/payment/
        ├── PaymentServiceApplication.java
        ├── controller/PaymentController.java
        ├── service/PaymentService.java
        ├── model/Transaction.java
        ├── repository/TransactionRepository.java
        └── dto/ (PaymentRequest, PaymentResponse)
```

---

## Tech Stack

| Technology       | Purpose                                      |
|-----------------|----------------------------------------------|
| Java 17          | Programming language                         |
| Spring Boot 3.2  | Framework for building REST APIs             |
| Spring Security  | Protects endpoints, handles login            |
| JWT (jjwt 0.11)  | Token-based authentication between services |
| Spring Data JPA  | Talks to the database using Java objects     |
| PostgreSQL       | Relational database (one per service)        |
| Lombok           | Removes boilerplate (auto-generates getters) |
| WebClient        | HTTP client for service-to-service calls     |
| Maven            | Build tool, dependency management            |
