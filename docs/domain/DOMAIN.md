# NPL Management System — Domain

## 1. Domain Overview

**Non-Performing Loans (NPLs)** are loans for which the borrower is experiencing financial difficulties and may be unable to meet their repayment obligations.

In the Italian banking system, non-performing loans are classified into three main categories:

- **Past-Due Exposures:** Loans with significant overdue payments, generally exceeding 90 days and meeting the applicable materiality thresholds.
- **Unlikely to Pay (UTP):** Loans for which the bank considers full repayment unlikely without actions such as realizing collateral, even if payments are not overdue.
- **Bad Loans (Sofferenze):** Exposures to borrowers considered insolvent or in substantially equivalent financial circumstances.

These classifications help banks monitor credit risk and manage potentially problematic loans.

## 2. Application Purpose

**NPL Management System** is a small, educational full-stack application designed to demonstrate modern enterprise software development practices in a banking context.

The application simulates interactions between bank customers and bank operators, focusing on loan management, customer transactions, credit classification, and event-driven notifications.

It uses synthetic data and simplified business rules. It is not intended for production use or regulatory compliance.

## 3. Actors and Features

### 3.1 Bank Operator

The Bank Operator interacts with the system through a web dashboard.

The operator can:

- **View Loans:** Consult all loans registered in the system.
- **View Customer Status:** Inspect customer information, account balances, existing loans, and credit classifications.
- **Manage Loan Requests:** Approve or reject new loan applications submitted by customers.
- **Classify Loans as Unlikely to Pay:** Mark loans as UTP when repayment is considered unlikely.
- **Classify Loans as Bad Loans:** Mark loans as _Sofferenze_ when the borrower is considered insolvent or in a substantially equivalent situation.

### 3.2 Customer

The Customer interacts with the system through a Kafka client that publishes events representing banking operations.

The customer can:

- **Pay Loan Installments:** Make payments toward existing loans.
- **Request New Loans:** Submit loan applications for evaluation.
- **Deposit Money:** Add funds to their bank account.
- **Withdraw Money:** Withdraw funds from their bank account, subject to the available balance.

## 4. Business Scenarios

### 4.1 Loan Application

1. A customer submits a new loan application through the Kafka client.
2. The system processes the request and notifies the Bank Operator.
3. The operator reviews the customer's financial status and existing loans.
4. The operator approves or rejects the application.
5. The system updates the loan application's status.

### 4.2 Customer Financial Recovery

1. A customer has one or more loans classified as Unlikely to Pay or Bad Loans.
2. The customer deposits money into their bank account.
3. The system processes the deposit event.
4. The Bank Operator receives a notification.
5. The operator reviews the customer's updated financial situation and may decide whether a credit classification reassessment is appropriate.

A deposit does not automatically change the classification of an existing loan.

### 4.3 Overdue Loan Installments

1. A customer fails to pay a loan installment by its due date.
2. The system tracks the number of days the installment remains overdue.
3. If an installment becomes more than 90 days overdue, the system flags the loan for review.
4. The Bank Operator can inspect the exposure and determine whether further action is required.

In real banking systems, classification as a past-due non-performing exposure also depends on regulatory materiality thresholds and other applicable criteria. Therefore, the application uses the 90-day threshold as a simplified monitoring rule rather than an automatic regulatory classification.

## 5. References

The domain definitions are based on the following institutional sources:

- **Banca d'Italia:** [Non-Performing Loans in the Italian Banking System](https://www.bancaditalia.it/media/approfondimenti/2017/npl/NPL_stampabile.pdf)
- **European Central Bank (ECB):** [What are Non-Performing Loans (NPLs)?](https://www.bankingsupervision.europa.eu/about/banking-supervision-explained/html/npl.en.html)
- **European Central Bank (ECB):** [Banking Supervision Glossary — Non-Performing Loans](https://www.bankingsupervision.europa.eu/services/glossary/html/act2n.en.html)
