# NPL Management System

A full-stack demo application designed to simulate banking operations and **Non-Performing Loan (NPL)** management.

The project demonstrates enterprise software development practices using **React, Spring Boot, PostgreSQL, and Apache Kafka**, combining REST APIs with event-driven communication.

> **Disclaimer:** This application is intended for educational and demonstration purposes only. It uses synthetic data and simplified banking rules.

## Features

The system supports two actors:

**Bank Operator** — Uses a React dashboard to:

- View customers and their loans.
- Approve or reject loan applications.
- Classify loans as Unlikely to Pay (UTP) or Bad Loans.
- Receive real-time notifications about loan applications and relevant customer transactions.

**Customer** — Uses a Kafka client to:

- Request new loans.
- Pay loan installments.
- Deposit money into a bank account.
- Withdraw money from a bank account.

For more details, see [Domain Documentation](docs/domain/DOMAIN.md) and [Architecture Documentation](docs/architecture/ARCHITECTURE.md).

## Tech Stack

| Component               | Technology                  |
| ----------------------- | --------------------------- |
| Frontend                | React, TypeScript, Vite     |
| Backend                 | Java 21, Spring Boot, Maven |
| Database                | PostgreSQL                  |
| Messaging               | Apache Kafka                |
| Real-time Notifications | Server-Sent Events (SSE)    |
| Infrastructure          | Docker Compose              |

## How to Run

### Prerequisites

- **Java 25** (see `.sdkmanrc`)
- **Node.js 24** and npm (see `.nvmrc`)
- **Docker Engine or Docker Desktop** with Docker Compose
- **Git**

The backend includes the Maven Wrapper, so a separate Maven installation is optional. Docker Compose starts PostgreSQL and a single-node Kafka broker for local development.

### 1. Clone the Repository

```bash
git clone https://github.com/CiccioTecchio/my-npl-management.git
cd my-npl-management
```

### 2. Configure Local Services

Copy the example environment file and replace all placeholder values. Use `5433` for `POSTGRES_HOST_PORT` if your host PostgreSQL already uses `5432`. Set `KAFKA_HOST_PORT` to an available port (default `9092`).

```bash
cp .env.example .env
# Edit .env: POSTGRES_DB, POSTGRES_USER, POSTGRES_PASSWORD, POSTGRES_HOST_PORT, KAFKA_HOST_PORT
```

The `.env` file is ignored by Git. Both Docker Compose and Spring Boot read it from the repository root.

### 3. Start PostgreSQL and Kafka

```bash
npm run infra:up
```

Docker exposes PostgreSQL at `localhost:5433` when `POSTGRES_HOST_PORT=5433`, and Kafka at `localhost:9092` when `KAFKA_HOST_PORT=9092`. To check their status, run:

```bash
docker compose -f infra/docker-compose.yml ps
```

To verify that the Kafka broker responds, list its topics (an empty list is expected until topics are created):

```bash
docker compose -f infra/docker-compose.yml exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:19092 --list
```

### 4. Start the Backend

In a new terminal, from the repository root:

```bash
npm run dev:backend
```

The API starts at `http://localhost:8080`. Spring Boot uses the database and Kafka port values from `.env`. Kafka is connected, but the backend does not yet publish or consume application events.

### 5. Start the Frontend

In another terminal, from the repository root:

```bash
npm install
npm run dev:frontend
```

Open `http://localhost:5173`. Vite proxies `/api` requests to the backend on port `8080`.

To stop both infrastructure containers later, run:

```bash
npm run infra:down
```
