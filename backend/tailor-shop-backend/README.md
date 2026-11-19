# Tailor Shop Backend

A complete, production-ready REST API for managing a Tailoring & Clothing Shop.

## Features

- **Authentication & Authorization**: JWT-based authentication with role-based access control (ADMIN, MANAGER, SELLER, TAILOR, CASHIER)
- **Customer Management**: Full CRUD with search, pagination, and measurement history tracking
- **Product Management**: Products with categories, brands, inventory tracking, low stock alerts
- **Inventory Management**: Stock in/out/adjustment/damage/return with transaction history
- **Fabric Management**: Fabric inventory with supplier relationships and meter-based stock
- **Purchase Management**: Purchase orders from suppliers with automatic inventory updates
- **Tailoring Orders**: Core business module with status workflow (PENDING → DELIVERED)
- **Ready-Made Sales**: POS-style sales with automatic stock deduction and payment processing
- **Payment Processing**: Multiple payment methods with balance tracking
- **Expense Tracking**: Categorized expenses for financial reporting
- **Dashboard**: Real-time statistics and KPIs
- **Reporting**: Sales, revenue, expense, profit, tailoring, and inventory reports
- **Audit Logging**: Complete audit trail for all system actions

## Technology Stack

- **Java 17**
- **Spring Boot 3.3**
- **Spring Data JPA** with Hibernate
- **Spring Security** with JWT
- **MySQL** 8.0
- **Liquibase** for database migrations
- **MapStruct** for DTO mapping
- **Lombok** for boilerplate reduction
- **SpringDoc OpenAPI** for Swagger documentation
- **JUnit 5 & Mockito** for testing

## Architecture

```
src/main/java/com/leangsim/tailorshop/
├── config/          # Security, OpenAPI, Jackson, Web configuration
├── controller/      # REST controllers (19 endpoints)
├── service/         # Business logic interfaces
├── service/impl/    # Business logic implementations
├── repository/      # Spring Data JPA repositories
├── entity/          # JPA entities
├── dto/             # Request/Response DTOs
├── mapper/          # MapStruct mappers
├── specification/   # JPA Specifications for filtering
├── security/        # JWT, filters, user details
├── exception/       # Global exception handling
├── enums/           # Application enums
├── response/        # API response wrappers
├── validation/      # Custom validators
└── util/            # Utility classes
```

## Prerequisites

- Java 17+
- Maven 3.9+
- MySQL 8.0+
- Docker & Docker Compose (optional)

## How to Run Locally

1. Clone the repository
2. Configure `application-dev.yml` with your MySQL credentials
3. Create the database: `CREATE DATABASE tailor_shop;`
4. Build and run:

```bash
mvn clean compile
mvn spring-boot:run
```

The application starts on `http://localhost:8080`.

## How to Run with Docker

```bash
docker-compose up --build
```

This starts both the application and MySQL database.

## Swagger Documentation

After starting the application, access Swagger UI at:
`http://localhost:8080/api/v1/swagger-ui.html`

## Authentication Flow

1. Register a user via `POST /api/v1/auth/register`
2. Login via `POST /api/v1/auth/login` to get JWT tokens
3. Use the access token in the `Authorization: Bearer <token>` header for all subsequent requests
4. Refresh the token via `POST /api/v1/auth/refresh?refreshToken=<token>`
5. Logout invalidates the current token

## Database Schema

The application uses Liquibase migrations to create and maintain the database schema. All migrations are in `src/main/resources/db/changelog/`.

### Key Tables

- `users` - System users with roles and permissions
- `roles` - Application roles
- `permissions` - Fine-grained permissions
- `customers` - Customer records
- `measurements` - Customer measurements (append-only history)
- `products` - Ready-made products
- `categories` / `brands` - Product classification
- `inventory_transactions` - Immutable stock movement records
- `fabrics` - Fabric inventory
- `fabric_transactions` - Fabric movement records
- `suppliers` - Supplier records
- `purchases` / `purchase_items` - Purchase orders
- `sales` / `sale_items` - Sales transactions
- `payments` - Payment records
- `tailoring_orders` / `tailoring_order_status_history` - Tailoring orders
- `expenses` - Business expenses
- `audit_logs` - System audit trail

## Testing

```bash
mvn clean test
```

Tests cover authentication, authorization, CRUD operations, stock management, sales, payments, tailoring orders, status transitions, and measurement history preservation.

## Build Verification

```bash
mvn clean test
mvn clean package
```

## Environment Variables

Copy `.env.example` to `.env` and configure:

```env
DB_HOST=mysql
DB_PORT=3306
DB_NAME=tailor_shop
DB_USERNAME=root
DB_PASSWORD=change_me
JWT_SECRET=change_me
JWT_ACCESS_EXPIRATION=900000
JWT_REFRESH_EXPIRATION=604800000
SPRING_PROFILES_ACTIVE=prod
```

## License

MIT License
