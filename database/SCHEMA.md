# Database Schema

This document describes the proposed database schema for the NPL management system, including entity relationships and their main attributes.

```mermaid
flowchart LR
    OPERATOR[Operator] ---|"(0,N)"| MANAGES{Manages}
    MANAGES ---|"(1,1)"| BANK_ACCOUNT[Bank Account]
    BANK_ACCOUNT ---|"(1,1)"| OWNS{Owns}
    OWNS ---|"(1,1)"| CUSTOMER[Customer]

    OPERATOR ---|"(0,N)"| REVIEWS{Reviews}
    REVIEWS ---|"(1,1)"| LOAN_REQUEST[Loan Request]
    LOAN_REQUEST ---|"(1,1)"| SUBMITS{Submits}
    SUBMITS ---|"(0,N)"| CUSTOMER
    LOAN_REQUEST ---|"(0,1)"| GENERATES{Generates}
    GENERATES ---|"(1,1)"| LOAN[Loan]

    OPERATOR ---|"(0,N)"| CHECKS{Checks}
    CHECKS ---|"(1,1)"| LOAN[Loan]
    LOAN ---|"(1,1)"| OWNS_LOAN{Owns}
    OWNS_LOAN ---|"(0,N)"| CUSTOMER
    LOAN ---|"(0,N)"| HAS{Has}
    HAS ---|"(1,1)"| INSTALLMENT[Installment]
    INSTALLMENT ---|"(0,1)"| PAYS{Pays}
    PAYS ---|"(0,N)"| CUSTOMER

    classDef entity fill:#171d27,stroke:#3d5a80,color:#d6d9df
    classDef relationship fill:#201900,stroke:#735400,color:#d6d9df
    class OPERATOR,BANK_ACCOUNT,CUSTOMER,LOAN_REQUEST,LOAN,INSTALLMENT entity
    class MANAGES,OWNS,REVIEWS,SUBMITS,GENERATES,CHECKS,OWNS_LOAN,HAS,PAYS relationship
```

## Entities

### Operator

Manages accounts, reviews loan requests and monitors loans.

| Attribute       | Type           | Constraints      | Description          |
| --------------- | -------------- | ---------------- | -------------------- |
| `operator_id`   | `bigint`       | Primary key      | Operator identifier. |
| `username`      | `varchar(100)` | Not null, unique | Login name.          |
| `password_hash` | `varchar(255)` | Not null         | Password hash.       |
| `first_name`    | `varchar(100)` | Not null         | First name.          |
| `last_name`     | `varchar(100)` | Not null         | Last name.           |

### Customer

Owns an account and loans, submits loan requests and pays installments.

| Attribute       | Type           | Constraints | Description          |
| --------------- | -------------- | ----------- | -------------------- |
| `customer_id`   | `bigint`       | Primary key | Customer identifier. |
| `first_name`    | `varchar(100)` | Not null    | First name.          |
| `last_name`     | `varchar(100)` | Not null    | Last name.           |
| `date_of_birth` | `date`         | Not null    | Date of birth.       |

### Bank Account

Stores the customer's account and its current balance.

| Attribute     | Type            | Constraints                              | Description                    |
| ------------- | --------------- | ---------------------------------------- | ------------------------------ |
| `iban`        | `varchar(34)`   | Primary key                              | Account identifier.            |
| `customer_id` | `bigint`        | Not null, unique, foreign key → Customer | Account owner.                 |
| `operator_id` | `bigint`        | Not null, foreign key → Operator         | Operator managing the account. |
| `opened_at`   | `date`          | Not null                                 | Opening date.                  |
| `balance`     | `numeric(19,2)` | Not null, non-negative                   | Current account balance.       |

The unique customer reference permits at most one account per customer. Ensuring that every customer has an account requires an additional creation rule; this foreign key alone does not enforce it.

### Loan Request

Records a customer's application for review by an operator. A request may generate at most one loan, or no loan.

| Attribute          | Type                       | Constraints                      | Description                                   |
| ------------------ | -------------------------- | -------------------------------- | --------------------------------------------- |
| `loan_request_id`  | `bigint`                   | Primary key                      | Request identifier.                           |
| `customer_id`      | `bigint`                   | Not null, foreign key → Customer | Customer submitting the request.              |
| `operator_id`      | `bigint`                   | Not null, foreign key → Operator | Operator assigned to review the request.      |
| `requested_amount` | `numeric(19,2)`            | Not null, positive               | Amount requested.                             |
| `submitted_at`     | `timestamp with time zone` | Not null                         | Submission time.                              |
| `status`           | `varchar(20)`              | Not null                         | Review status: pending, approved or rejected. |

### Loan

Represents a financing arrangement monitored by an operator.

| Attribute               | Type            | Constraints                                  | Description                       |
| ----------------------- | --------------- | -------------------------------------------- | --------------------------------- |
| `loan_id`               | `bigint`        | Primary key                                  | Loan identifier.                  |
| `loan_request_id`       | `bigint`        | Not null, unique, foreign key → Loan Request | Request that originated the loan. |
| `operator_id`           | `bigint`        | Not null, foreign key → Operator             | Operator monitoring the loan.     |
| `customer_id`           | `bigint`        | Not null, foreign key → Customer             | Customer who owns the loan.       |
| `principal_amount`      | `numeric(19,2)` | Not null, positive                           | Original amount financed.         |
| `started_at`            | `date`          | Not null                                     | Loan start date.                  |
| `credit_classification` | `varchar(30)`   | Not null                                     | Current credit classification.    |

Each loan originates from exactly one request. The loan's customer must match the customer who submitted that request. The foreign keys alone do not enforce this cross-entity rule; the backend must validate it when creating the loan.

### Installment

Represents an amount due for a loan, paid in full or not paid.

| Attribute             | Type                       | Constraints                      | Description                            |
| --------------------- | -------------------------- | -------------------------------- | -------------------------------------- |
| `installment_id`      | `bigint`                   | Primary key                      | Installment identifier.                |
| `loan_id`             | `bigint`                   | Not null, foreign key → Loan     | Loan to which the installment belongs. |
| `amount`              | `numeric(19,2)`            | Not null, positive               | Full amount due.                       |
| `due_date`            | `date`                     | Not null                         | Payment due date.                      |
| `paid_at`             | `timestamp with time zone` | Nullable                         | Payment time; null when unpaid.        |
| `paid_by_customer_id` | `bigint`                   | Nullable, foreign key → Customer | Customer who paid; null when unpaid.   |

`paid_at` and `paid_by_customer_id` must either both be null or both be present. The customer paying an installment must be the loan's customer. An installment more than 90 days overdue is flagged for review, not automatically assigned a regulatory classification.

## Relationships

- Each bank account belongs to exactly one customer and is managed by exactly one operator.
- Each loan request belongs to exactly one customer and is assigned to exactly one operator.
- Each loan belongs to exactly one customer and is checked by exactly one operator; a customer may own multiple loans.
- Each installment belongs to exactly one loan and can be paid by one customer. A customer can pay multiple installments.
- Customers and operators may have no loan requests, and operators may have no loans or bank accounts assigned.
- Each loan originates from exactly one loan request; a request may generate no loan or one loan. The customer on the loan must be the customer who submitted the request.

## Simplifications for educational purposes

As mentioned earlier, this app is intended for educational purposes and is primarily designed to demonstrate how an NPL management system is built. For this reason, the following simplifications have been made:

1. I have chosen to manage a single operator who monitors accounts and loan applications and updates the status of loans
2. Accounts, applications and loans can only belong to a single customer
3. An installment is either unpaid or paid in full; partial payments are not supported.
