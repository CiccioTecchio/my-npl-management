package dev.francescovicidomini.npl_backend.models;

import java.math.BigDecimal;
import java.time.Instant;

import dev.francescovicidomini.npl_backend.models.enums.LoanRequestStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "loan_request")
public class LoanRequest {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long loanRequestId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "customer_id", nullable = false)
  private Customer customer;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "operator_id", nullable = false)
  private Operator operator;

  @Column(nullable = false, precision = 19, scale = 2)
  @NotNull
  @Positive
  private BigDecimal requestedAmount;

  @Column(nullable = false)
  private Instant submittedAt;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private LoanRequestStatus status;

  public LoanRequest() {
  }

  public Long getLoanRequestId() {
    return loanRequestId;
  }

  public Customer getCustomer() {
    return customer;
  }

  public Operator getOperator() {
    return operator;
  }

  public BigDecimal getRequestedAmount() {
    return requestedAmount;
  }

  public Instant getSubmittedAt() {
    return submittedAt;
  }

  public LoanRequestStatus getStatus() {
    return status;
  }
}
