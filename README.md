# E-Commerce Microservices Application

A backend e-commerce application built using Java and Spring Boot, following a microservices architecture.

The project consists of independently developed services that communicate with each other to support core e-commerce functionalities.

## Project Overview

This project demonstrates the development of a scalable e-commerce backend using a microservices architecture.

Each microservice is responsible for a specific business capability and can be developed, maintained, and deployed independently.

The application currently includes the following core functionalities:

- Product management
- User registration and authentication
- JWT-based authorization and role management
- User address management
- Shopping cart management
- Order management
- Service discovery and inter-service communication

## Microservices

### 1. Product Service
Responsible for managing product information.

- Create products
- Retrieve product details
- Update product information
- Manage product stock

### 2. User Service
Responsible for user management and authentication.

- User registration and login
- JWT-based authentication
- Role-based authorization (USER and ADMIN)
- User profile management
- Address management

### 3. Cart Service
Responsible for managing shopping carts.

- Add products to cart
- Retrieve cart details
- Update cart item quantities
- Remove cart items
- Delete shopping cart

### 4. Order Service
Responsible for managing customer orders.

- Create orders
- Retrieve customer orders
- Retrieve order details
- Admin order management
- Product stock updates during order processing

### 5. Discovery Service
Responsible for service registration and discovery using Netflix Eureka.

- Register microservices
- Maintain service registry
- Enable service discovery for inter-service communication

## Technology Stack

### Backend
- Java 21
- Spring Boot
- Spring Data JPA
- Spring Security
- Spring Cloud OpenFeign
- Netflix Eureka

### Database
- PostgreSQL
- Flyway Database Migration

### Security
- JSON Web Token (JWT)
- BCrypt Password Hashing
- Role-Based Access Control

### Build Tool
- Apache Maven

### Development Tools
- IntelliJ IDEA
- Postman
- Git
- GitHub

## System Architecture

The application follows a microservices architecture where each service handles a specific business responsibility.

```mermaid
flowchart TD
    Client[Client / Postman]

    Client --> PS[Product Service]
    Client --> US[User Service]
    Client --> CS[Cart Service]
    Client --> OS[Order Service]

    DS[Discovery Service - Eureka]

    PS -. Registration .-> DS
    US -. Registration .-> DS
    CS -. Registration .-> DS
    OS -. Registration .-> DS

    CS <-->|OpenFeign| US
```

### Inter-Service Communication

- Services register themselves with the Discovery Service (Eureka).
- OpenFeign is used for communication between Cart Service and User Service.
- JWT is used to authenticate and authorize secured API requests.
- Each service manages its own database responsibilities.

## Service Ports

| Microservice | Port |
|---|---:|
| Product Service | 8081 |
| User Service | 8082 |
| Cart Service | 8083 |
| Order Service | 8084 |
| Discovery Service (Eureka) | 8761 |

## Database Design

The application uses PostgreSQL with a separate database for each microservice.

| Microservice | Database |
|---|---|
| Product Service | `product_db` |
| User Service | `user_db` |
| Cart Service | `cart_db` |
| Order Service | `order_db` |

### Database Migration

Flyway is used to manage database schema changes through version-controlled SQL migration scripts.

Each service maintains its own database migration scripts.

## Getting Started

### Prerequisites

Make sure the following tools are installed:

- Java 21
- Apache Maven
- PostgreSQL
- Git
- IntelliJ IDEA (recommended)

### 1. Clone the Repository

```bash
git clone https://github.com/p-divya-codes/ecommerce-microservices.git
```

Navigate to the project directory:

```bash
cd ecommerce-microservices
```

### 2. Configure PostgreSQL

Create the following databases:

- `product_db`
- `user_db`
- `cart_db`
- `order_db`

Flyway will manage the database schema migrations when each service starts.

### 3. Configure Environment Variables

Configure the following environment variables for the services that require them:

```text
DB_USERNAME=your_postgres_username
DB_PASSWORD=your_postgres_password
JWT_SECRET=your_base64_encoded_secret
```

Use the same JWT secret across services that validate tokens.

### 4. Start the Services

Start the services in the following order:

1. Discovery Service (8761)
2. Product Service (8081)
3. User Service (8082)
4. Cart Service (8083)
5. Order Service (8084)

Each service can be started independently using IntelliJ IDEA or Maven.

To start a service using Maven, navigate to its directory and run:

```bash
mvn spring-boot:run
```