# Database Schema

This document describes the proposed database schema for the NPL management system, including entity relationships and their main attributes.

The relationships and rules describe the intended design. `initialize.sql` is a standalone schema script; it is not a Flyway migration, and existing databases do not change when the script is edited.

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

    classDef entity fill:#171d27,stroke:#3d5a80,color:#d6d9df
    classDef relationship fill:#201900,stroke:#735400,color:#d6d9df
    class OPERATOR,BANK_ACCOUNT,CUSTOMER,LOAN_REQUEST,LOAN,INSTALLMENT entity
    class MANAGES,OWNS,REVIEWS,SUBMITS,GENERATES,CHECKS,OWNS_LOAN,HAS relationship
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

| Attribute                   | Type           | Constraints          | Description                                                     |
| --------------------------- | -------------- | -------------------- | --------------------------------------------------------------- |
| `customer_id`               | `bigint`       | Primary key          | Customer identifier.                                            |
| `first_name`                | `varchar(100)` | Not null             | First name.                                                     |
| `last_name`                 | `varchar(100)` | Not null             | Last name.                                                      |
| `date_of_birth`             | `date`         | Not null             | Date of birth.                                                  |
| `place_of_birth`            | `varchar(100)` | Not null             | Place of birth.                                                 |
| `municipality_of_residence` | `varchar(100)` | Not null             | Municipality of residence.                                      |
| `tax_code`                  | `varchar(16)`  | Not null, unique     | Italian tax code.                                               |

The tax code is stored explicitly. The SQL format check requires 16 uppercase letters or digits; it does not verify the checksum or the correctness of the assigned code.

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
| `status`           | `varchar(20)`              | Not null                         | Review status: `PENDING`, `APPROVED` or `REJECTED`. |

The Java model maps these values by name using `LoanRequestStatus`. `PENDING` means awaiting a decision; `APPROVED` and `REJECTED` record the operator's decision. Status transitions are not yet implemented.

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

Each loan originates from exactly one request. The loan's customer must match the customer who submitted that request. The foreign keys alone do not enforce this cross-entity rule; validation must be implemented in the backend when loan creation is added.

### Installment

Represents an amount due for a loan, paid in full or not paid.

| Attribute        | Type                       | Constraints                  | Description                                                         |
| ---------------- | -------------------------- | ---------------------------- | ------------------------------------------------------------------- |
| `installment_id` | `bigint`                   | Primary key                  | Installment identifier.                                             |
| `loan_id`        | `bigint`                   | Not null, foreign key → Loan | Loan to which the installment belongs.                              |
| `amount`         | `numeric(19,2)`            | Not null, positive           | Full amount due.                                                    |
| `due_date`       | `date`                     | Not null                     | Payment due date.                                                   |
| `paid_at`        | `timestamp with time zone` | Nullable                     | Payment time; null when unpaid.                                     |
| `status`         | `varchar(20)`              | Not null                     | Payment status assigned according to the due date and payment date. |

The customer paying an installment must be the owner of its loan; validation must be implemented when payment processing is added. The intended payment and current dates use the `Europe/Rome` time zone. The possible statuses are:

| Status      | Meaning                                                   |
| ----------- | --------------------------------------------------------- |
| `PENDING`   | Unpaid and due today or later.                            |
| `OVERDUE`   | Unpaid and overdue by 1 to 90 days.                       |
| `UNPAID`    | Unpaid and overdue by more than 90 days; flag for review. |
| `PAID`      | Paid on or before the due date.                           |
| `PAID_LATE` | Paid after the due date.                                  |

Status assignment and updates are not yet implemented. The SQL check restricts status values but does not ensure they agree with `paid_at` or `due_date`. More than 90 days overdue does not automatically imply a regulatory classification.

## Relationships

- Each bank account belongs to exactly one customer and is managed by exactly one operator.
- Each loan request belongs to exactly one customer and is assigned to exactly one operator.
- Each loan belongs to exactly one customer and is checked by exactly one operator; a customer may own multiple loans.
- Each installment belongs to exactly one loan; its owner can pay it in full. The schema does not record the payer separately.
- Customers and operators may have no loan requests, and operators may have no loans or bank accounts assigned.
- Each loan originates from exactly one loan request; a request may generate no loan or one loan. The customer on the loan must be the customer who submitted the request.

## Simplifications for educational purposes

As mentioned earlier, this app is intended for educational purposes and is primarily designed to demonstrate how an NPL management system is built. For this reason, the following simplifications have been made:

1. I have chosen to manage a single operator who monitors accounts and loan applications and updates the status of loans
2. Accounts, applications and loans can only belong to a single customer
3. An installment is either unpaid or paid in full; partial payments are not supported.

The single-operator rule and the full-payment rule are intended constraints; they are not enforced by the current schema alone.
