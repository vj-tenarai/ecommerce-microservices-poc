
# E-Commerce Microservices POC

A sample e-commerce backend application developed using
Java 17 and Spring Boot Microservices.

This project demonstrates microservices architecture,
service discovery, API Gateway routing, and communication
between independent services.

## 1. Technologies Used

- Java 17
- Spring Boot
- Spring Cloud
- Spring Cloud Netflix Eureka
- Spring Cloud Gateway
- Spring Cloud OpenFeign
- Spring Data JPA
- Hibernate
- PostgreSQL
- Maven
- REST APIs
- Postman

## 2. Microservices

| Service | Port | Responsibility |
|---|---:|---|
| API Gateway | 8080 | Entry point for client requests |
| Customer Service | 8081 | Customer management |
| Product Service | 8082 | Product management |
| Order Service | 8083 | Order processing |
| Eureka Server | 8761 | Service registration and discovery |

## 3. Architecture

The application consists of three business services,
one service registry, and one API Gateway.

The API Gateway routes incoming requests to the
appropriate microservice.

Eureka maintains the registered service instances.
OpenFeign is used by Order Service to communicate
with Customer and Product Services.

See `docs/architecture.md` for the architecture diagram.

## 4. Database Configuration

The application uses PostgreSQL with separate databases
for each business microservice.

| Service | Database |
|---|---|
| Customer Service | customer_db |
| Product Service | product_db |
| Order Service | order_db |

Run the database setup script:

`database/database.sql`

Configure the PostgreSQL connection details in each
service's `application.properties`.

Example:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/customer_db
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}
```

Each service manages its own database schema using JPA
and Hibernate.

## 5. API Gateway Routes

The API Gateway exposes the following routes:

| API Path | Destination |
|---|---|
| /api/customers/** | customer-service |
| /api/products/** | product-service |
| /api/orders/** | order-service |

Client applications can access the services through
the Gateway on port 8080.

Example:

`http://localhost:8080/api/customers`

## 6. How to Run the Application

### Prerequisites

- Java 17
- Maven
- PostgreSQL
- Git

### Step 1: Clone the repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd ecommerce-microservices-poc
```

### Step 2: Create PostgreSQL databases

Create the following databases:

- customer_db
- product_db
- order_db

Refer to `database/database.sql`.

### Step 3: Configure database credentials

Update the PostgreSQL connection settings in:

- customer-service/application.properties
- product-service/application.properties
- order-service/application.properties

Set the DB_PASSWORD environment variable or configure
the password according to your local environment.

### Step 4: Start Eureka Server

Open a terminal:

```bash
cd service-registry
mvn spring-boot:run
```

Eureka Dashboard:

http://localhost:8761

### Step 5: Start Customer Service

Open another terminal:

```bash
cd customer-service
mvn spring-boot:run
```

### Step 6: Start Product Service

Open another terminal:

```bash
cd product-service
mvn spring-boot:run
```

### Step 7: Start Order Service

Open another terminal:

```bash
cd order-service
mvn spring-boot:run
```

### Step 8: Start API Gateway

Open another terminal:

```bash
cd api-gateway
mvn spring-boot:run
```

Once all services are running, verify their registration
in the Eureka Dashboard.

## 7. Testing the APIs

Use Postman to test the application through the API Gateway.

Base URL:

`http://localhost:8080`

Example endpoints:

- Customer: `/api/customers`
- Product: `/api/products`
- Order: `/api/orders`

Refer to the Postman collection in the `postman`
folder, if included in the repository.

## 8. Key Concepts Demonstrated

- Independent microservices
- Service registration and discovery using Eureka
- API Gateway routing
- Service-to-service communication using OpenFeign
- Database separation
- REST API development
- JPA-based persistence
- Transaction management
- Exception handling

## 9. Project Structure

```text
ecommerce-microservices-poc/
├── customer-service/
├── product-service/
├── order-service/
├── service-registry/
├── api-gateway/
├── database/
│   └── database.sql
├── docs/
│   └── architecture.md
├── postman/
│   └── ecommerce-api-collection.json
├── README.md
└── .gitignore
```

## 10. Author

Developed as a Java Spring Boot Microservices
learning and demonstration project.
