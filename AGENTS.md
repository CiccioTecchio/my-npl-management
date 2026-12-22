<!-- CODEGRAPH_START -->
## CodeGraph

In repositories indexed by CodeGraph (a `.codegraph/` directory exists at the repo root), reach for it BEFORE grep/find or reading files when you need to understand or locate code:

- **MCP tool** (when available): `codegraph_explore` answers most code questions in one call — the relevant symbols' verbatim source plus the call paths between them, including dynamic-dispatch hops grep can't follow. Name a file or symbol in the query to read its current line-numbered source. If it's listed but deferred, load it by name via tool search.
- **Shell** (always works): `codegraph explore "<symbol names or question>"` prints the same output.

If there is no `.codegraph/` directory, skip CodeGraph entirely — indexing is the user's decision.
<!-- CODEGRAPH_END -->

## Project context

This repository is an educational NPL management system using synthetic data and simplified banking rules. Read `README.md`, `docs/architecture/ARCHITECTURE.md`, and `docs/domain/DOMAIN.md` before implementing domain behavior. Keep the implementation consistent with those documents; update the relevant document when a feature changes the intended behavior or architecture.

- `apps/front-end/`: React, TypeScript, Vite, Redux, Tailwind CSS, Jest, and React Testing Library. This is the bank operator dashboard.
- `apps/npl-backend/`: Java 25, Spring Boot, Maven, JPA, Flyway, Spring Kafka, and springdoc OpenAPI. This owns validation, business rules, persistence, REST APIs, and SSE notifications.
- `infra/docker-compose.yml`: local PostgreSQL and Kafka infrastructure. PostgreSQL is the authoritative store. The root `.env` supplies local configuration and must remain untracked; keep `.env.example` current.

The architecture assigns operator actions to REST, customer operations to Kafka, and operator notifications to SSE. The planned customer topics are `loan-applications`, `loan-payments`, `account-deposits`, and `account-withdrawals`. Kafka connectivity is configured, but application producers, consumers, and these topics are not yet implemented. Do not describe planned behavior as already working.

## Implementation rules

- Write all generated source code in English, including identifiers, comments, test names, API names, log messages, and technical documentation in code. User-facing text can follow product requirements.
- Keep business rules in the backend. The frontend presents state and calls backend APIs; it must not become the source of truth for balances, loan status, or credit classification.
- Validate all incoming REST requests and Kafka events in the backend. Make financial event processing idempotent so duplicate Kafka messages cannot apply the same transaction twice.
- Follow the domain rules: a deposit does not automatically change a loan classification; an installment more than 90 days overdue is flagged for review, not automatically given a regulatory classification.
- Use Flyway migrations for database schema changes. Do not depend on JPA schema generation to evolve persisted data.

## Tests required for every feature

- For every product feature, add or update unit tests in **both the frontend and backend**. Do not mark the feature complete until both suites cover its behavior and the contract between the layers. If the feature appears to affect only one layer, identify and test the corresponding behavior or contract in the other layer.
- Cover favorable cases, negative cases, and edge cases. In particular, test invalid input, missing data, state transitions, duplicate events, and boundary values where relevant.
- Keep unit tests isolated from external services. Add focused integration tests when behavior depends on PostgreSQL, Kafka, REST wiring, or SSE delivery; integration tests supplement rather than replace unit tests.
- Run `npm run test:frontend` and `npm run test:backend` from the repository root, plus the relevant build or lint command. Report any test that could not be run and why.

## API documentation

- Document every new or changed HTTP API using the OpenAPI specification. Keep the springdoc-generated contract accurate with the implementation.
- Describe each operation's purpose, path and method, parameters, request and response schemas, success status codes, error responses, and authentication requirements when applicable. Document SSE endpoints and their event payloads as well.
- Add or update OpenAPI annotations and schema descriptions alongside the controller and DTO changes. Check the generated `/v3/api-docs` when API behavior changes.
