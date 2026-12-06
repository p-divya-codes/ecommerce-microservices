# E-Commerce Microservices Application

A backend e-commerce application built using Java and Spring Boot, following a microservices architecture.

The project consists of independently developed services that communicate with each other using synchronous and asynchronous communication to support core e-commerce functionalities.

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
- Asynchronous communication using Apache Kafka
- Order confirmation email notifications
- Kafka message retry and Dead Letter Topic handling

## Microservices

### 1. Product Service

Responsible for managing product information.

- Create products
- Retrieve product details
- Update product information
- Manage product stock
- Validate product availability
- Handle stock updates during order processing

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
- Order cancellation
- Order status management
- Publish order creation events to Kafka
- Asynchronous communication with Notification Service

### 5. Discovery Service

Responsible for service registration and discovery using Netflix Eureka.

- Register microservices
- Maintain service registry
- Enable service discovery for inter-service communication

### 6. Notification Service

Responsible for processing order events and sending order confirmation emails.

- Consume order creation events from Kafka
- Process order details asynchronously
- Send order confirmation emails using Spring Mail
- Integrate with Mailtrap for email testing
- Implement Kafka message retry handling
- Forward messages that fail processing to a Dead Letter Topic (DLT)

## Technology Stack

### Backend

- Java 21
- Spring Boot
- Spring Data JPA
- Spring Security
- Spring Cloud OpenFeign
- Netflix Eureka
- Spring for Apache Kafka

### Database

- PostgreSQL
- Flyway Database Migration

### Messaging and Asynchronous Communication

- Apache Kafka
- Kafka Producer and Consumer
- KafkaTemplate
- Spring Kafka `@KafkaListener`
- Kafka Retry Mechanism
- Dead Letter Topic (DLT)

### Email Notifications

- Spring Boot Mail
- JavaMailSender
- Mailtrap SMTP (Email Sandbox)

### Security

- JSON Web Token (JWT)
- BCrypt Password Hashing
- Role-Based Access Control

### Build Tool

- Apache Maven

### Development and Infrastructure Tools

- IntelliJ IDEA
- Postman
- Docker
- Git
- GitHub

## System Architecture

The application follows a microservices architecture where each service handles a specific business responsibility.

The services communicate using OpenFeign for synchronous communication and Apache Kafka for asynchronous event-driven communication.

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
    OS <-->|OpenFeign| US
    OS <-->|OpenFeign| CS
    OS <-->|OpenFeign| PS

    OS -->|OrderCreatedEvent| K[Apache Kafka]
    K -->|order-created topic| NS[Notification Service]

    NS --> ES[EmailNotificationService]
    ES --> MT[Mailtrap SMTP Sandbox]
```

## Inter-Service Communication

The application uses two communication approaches:

### Synchronous Communication

- Services register themselves with the Discovery Service (Eureka).
- OpenFeign is used for communication between microservices.
- Cart Service communicates with User Service to retrieve customer information.
- Order Service communicates with User Service, Cart Service and Product Service.
- JWT is used to authenticate and authorize secured API requests.

### Asynchronous Communication Using Kafka

Apache Kafka is used for asynchronous communication between Order Service and Notification Service.

The event-driven communication flow works as follows:

1. A customer successfully places an order.
2. Order Service saves the order in PostgreSQL.
3. After the database transaction commits, Order Service publishes an `OrderCreatedEvent`.
4. Kafka Producer sends the event to the `order-created` topic.
5. Notification Service consumes the event using `@KafkaListener`.
6. Notification Service processes the order details and sends an order confirmation email.
7. Mailtrap captures the email for testing.

### Kafka Topics

| Topic | Purpose |
|---|---|
| `order-created` | Stores newly created order events |
| `order-created-dlt` | Stores messages that fail processing after configured retries |

### Kafka Error Handling

The Notification Service implements message retry and Dead Letter Topic handling.

- Failed message processing is retried twice after the initial attempt.
- A one-second delay is configured between retries.
- If all three processing attempts fail, the message is forwarded to `order-created-dlt`.
- Failed messages can be inspected and manually reprocessed.

## Service Ports

| Microservice / Component | Port |
|---|---:|
| Product Service | 8081 |
| User Service | 8082 |
| Cart Service | 8083 |
| Order Service | 8084 |
| Discovery Service (Eureka) | 8761 |
| Kafka Broker | 9092 |
| Notification Service | Kafka Consumer (no REST endpoint currently exposed) |

## Database Design

The application uses PostgreSQL with a separate database for each microservice.

| Microservice | Database |
|---|---|
| Product Service | `product_db` |
| User Service | `user_db` |
| Cart Service | `cart_db` |
| Order Service | `order_db` |
| Notification Service | No database currently configured |

### Database Migration

Flyway is used to manage database schema changes through version-controlled SQL migration scripts.

Each service maintains its own database migration scripts.

## Getting Started

### Prerequisites

Make sure the following tools are installed:

- Java 21
- Apache Maven
- PostgreSQL
- Docker Desktop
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

MAILTRAP_USERNAME=your_mailtrap_username
MAILTRAP_PASSWORD=your_mailtrap_password
MAIL_FROM=no-reply@ecommerce.local
```

Use the same JWT secret across services that validate tokens.

Mailtrap credentials are used by Notification Service for testing email delivery.

Never commit actual credentials or secrets to GitHub.

### 4. Start Kafka Using Docker

Make sure Docker Desktop is running.

Start the Kafka container:

```bash
docker run -d \
  --name kafka \
  -p 9092:9092 \
  apache/kafka:4.4.0
```

Verify that the Kafka container is running:

```bash
docker ps
```

### 5. Create Kafka Topics

Create the main order event topic:

```bash
docker exec kafka /opt/kafka/bin/kafka-topics.sh \
--create \
--topic order-created \
--bootstrap-server localhost:9092 \
--partitions 1 \
--replication-factor 1
```

Create the Dead Letter Topic:

```bash
docker exec kafka /opt/kafka/bin/kafka-topics.sh \
--create \
--topic order-created-dlt \
--bootstrap-server localhost:9092 \
--partitions 1 \
--replication-factor 1
```

Verify the topics:

```bash
docker exec kafka /opt/kafka/bin/kafka-topics.sh \
--list \
--bootstrap-server localhost:9092
```

### 6. Start the Services

Start the services in the following order:

1. Discovery Service (8761)
2. Product Service (8081)
3. User Service (8082)
4. Cart Service (8083)
5. Order Service (8084)
6. Notification Service

Make sure Kafka is running before starting Order Service and Notification Service.

Each service can be started independently using IntelliJ IDEA or Maven.

To start a service using Maven, navigate to its directory and run:

```bash
mvn spring-boot:run
```

### 7. Test the Application

The following workflow can be used to test the application:

1. Register and log in as a customer.
2. Add products to the shopping cart.
3. Create an order.
4. Verify that Order Service publishes an `OrderCreatedEvent` to Kafka.
5. Verify that Notification Service consumes the event.
6. Check Mailtrap for the order confirmation email.
7. Test message retry and Dead Letter Topic handling by simulating email delivery failures.

## Future Enhancements

- Dockerize all microservices
- Docker Compose for running the complete application
- API Gateway integration
- Automated CI/CD using GitHub Actions
- Cloud deployment using AWS
- Improved failed-message recovery and duplicate-event protection
- Production email delivery integration

## Version Control

The project is maintained using Git and GitHub.

Each microservice is maintained as an independent Maven project within a common repository (monorepo).

Feature branches and Pull Requests are used to manage changes and integrate features into the main branch.
