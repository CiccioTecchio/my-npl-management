# NPL Management System — Architecture

## 1. Overview

**NPL Management System** is a demo application designed to simulate banking operations and Non-Performing Loan (NPL) management using a modern enterprise technology stack.

The system follows a simple architecture combining synchronous REST APIs for bank operators and asynchronous Kafka messaging for customer operations.

The architecture consists of four main components:

1. **PostgreSQL Database**
2. **Spring Boot Application Server**
3. **React Web Application**
4. **Kafka Client**

An Apache Kafka broker provides the messaging infrastructure between the Kafka Client and the Application Server.

## 2. System Architecture

```mermaid
flowchart TB
    Operator["Bank Operator"]
    Customer["Customer"]

    subgraph Frontend["Frontend"]
        UI["React + TypeScript<br/>Operator Dashboard"]
    end

    subgraph Backend["Backend"]
        API["Spring Boot<br/>Application Server"]
    end

    subgraph Messaging["Messaging Infrastructure"]
        Kafka["Apache Kafka<br/>Event Broker"]
        Client["Kafka Client"]
    end

    subgraph Persistence["Persistence"]
        DB[("PostgreSQL")]
    end

    Operator --> UI
    Customer --> Client

    UI <-->|REST API| API
    Client -->|Publish Events| Kafka
    Kafka -->|Consume Events| API

    API <-->|Read / Write| DB
    API -.->|Notifications via SSE| UI
```

## 3. Components

### 3.1 PostgreSQL Database

PostgreSQL provides persistent storage for the application.

It stores:

- Bank operator credentials (securely hashed passwords).
- Customer information.
- Customer bank accounts and balances.
- Loans and their credit classifications.
- Loan applications and payment records.

The database is accessed exclusively through the Spring Boot Application Server.

### 3.2 Spring Boot Application Server

The Application Server implements the business logic and exposes REST APIs consumed by the React application.

Its responsibilities include:

- Authenticating the bank operator.
- Managing customers, accounts, and loans.
- Approving or rejecting loan applications.
- Updating loan credit classifications.
- Processing customer operations received through Kafka.
- Persisting application data in PostgreSQL.
- Generating notifications for the operator.

The backend also exposes a Server-Sent Events (SSE) endpoint to deliver real-time notifications to the React dashboard.

### 3.3 React Web Application

The React application provides the Bank Operator dashboard.

It communicates with the Application Server through REST APIs and receives notifications through SSE.

The operator can:

- View existing loans.
- Inspect customer information and financial status.
- Approve or reject loan applications.
- Classify loans as Unlikely to Pay (UTP).
- Classify loans as Bad Loans (Sofferenze).
- Receive notifications about new loan applications and deposits made by customers with deteriorated loans.

### 3.4 Kafka Client

The Kafka Client simulates customer interactions with the banking system.

Instead of using a graphical interface, customers submit operations by publishing messages to dedicated Kafka topics.

Supported operations include:

- Loan applications.
- Loan installment payments.
- Bank account deposits.
- Bank account withdrawals.

The Spring Boot Application Server consumes these messages, validates the operations, applies business rules, and updates the database.

## 4. Kafka Topics

Each customer operation is associated with a dedicated Kafka topic.

| Topic                 | Description                                   |
| --------------------- | --------------------------------------------- |
| `loan-applications`   | New loan applications submitted by customers. |
| `loan-payments`       | Payments toward existing loans.               |
| `account-deposits`    | Money deposited into customer accounts.       |
| `account-withdrawals` | Money withdrawn from customer accounts.       |

Events include the identifiers and information required to process each operation.

The backend is responsible for validating incoming messages and ensuring that invalid or duplicate operations do not corrupt application data.

## 5. Main Communication Flows

### 5.1 Loan Application

```mermaid
sequenceDiagram
    actor Customer
    participant Client as Kafka Client
    participant Kafka
    participant Server as Spring Boot
    participant DB as PostgreSQL
    participant UI as React Dashboard
    actor Operator

    Customer->>Client: Request new loan
    Client->>Kafka: Publish loan application
    Kafka->>Server: Consume application event
    Server->>DB: Save pending application
    Server-->>UI: Notify new application (SSE)
    UI-->>Operator: Display notification

    Operator->>UI: Approve / Reject
    UI->>Server: REST request
    Server->>DB: Update application status
```

### 5.2 Customer Deposit and Credit Review

```mermaid
sequenceDiagram
    actor Customer
    participant Client as Kafka Client
    participant Kafka
    participant Server as Spring Boot
    participant DB as PostgreSQL
    participant UI as React Dashboard
    actor Operator

    Customer->>Client: Deposit money
    Client->>Kafka: Publish deposit event
    Kafka->>Server: Consume deposit event
    Server->>DB: Update account balance
    Server->>DB: Check customer's loan classifications

    opt Customer has UTP or Bad Loans
        Server-->>UI: Send notification (SSE)
        UI-->>Operator: Display notification
        Operator->>UI: Review customer status
        opt Classification change required
            Operator->>UI: Update credit classification
            UI->>Server: REST request
            Server->>DB: Save new classification
        end
    end
```

## 6. Technology Stack

| Layer                   | Technology               |
| ----------------------- | ------------------------ |
| Frontend                | React, TypeScript, Vite  |
| Backend                 | Java, Spring Boot        |
| REST Communication      | HTTP / JSON              |
| Real-time Notifications | Server-Sent Events (SSE) |
| Asynchronous Messaging  | Apache Kafka             |
| Database                | PostgreSQL               |
| Database Migrations     | Flyway                   |
| Infrastructure          | Docker Compose           |
| Version Control         | Git                      |
| CI/CD                   | GitHub Actions           |

## 7. Design Principles

The application follows a small set of architectural principles:

- **Separation of Concerns:** The frontend handles presentation, the backend implements business logic, and PostgreSQL manages persistence.
- **Event-Driven Communication:** Customer operations are submitted asynchronously through Kafka.
- **Single Source of Truth:** PostgreSQL stores the authoritative application state.
- **Backend Validation:** All incoming operations are validated by the Application Server.
- **Idempotent Processing:** Duplicate Kafka messages must not result in duplicate financial transactions.
- **Simplicity:** The system uses a single Spring Boot application rather than multiple microservices.

This architecture is intentionally simplified for educational and demonstration purposes.
