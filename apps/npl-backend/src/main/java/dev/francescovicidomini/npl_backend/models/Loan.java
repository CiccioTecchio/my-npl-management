package dev.francescovicidomini.npl_backend.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import dev.francescovicidomini.npl_backend.models.enums.CreditClassificationStatus;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "loan")
public class Loan {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long loanId;

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "loan_request_id", nullable = false, unique = true)
  @NotNull
  private LoanRequest loanRequest;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "operator_id", nullable = false)
  private Operator operator;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "customer_id", nullable = false)
  @NotNull
  private Customer customer;

  @Column(nullable = false, precision = 19, scale = 2)
  @NotNull
  @Positive
  private BigDecimal principalAmount;

  @Column(nullable = false)
  private LocalDate startedAt;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 30)
  private CreditClassificationStatus creditClassification;

  @OneToMany(mappedBy = "loan", fetch = FetchType.LAZY)
  @OrderBy("dueDate ASC")
  private List<Installment> installments = new ArrayList<>();

  public Loan() {
  }

  @Transient
  @AssertTrue(message = "Loan customer must match the loan request customer")
  public boolean isCustomerConsistent() {
    if (customer == null || loanRequest == null || loanRequest.getCustomer() == null) {
      return false;
    }
    Customer requestCustomer = loanRequest.getCustomer();
    if (customer == requestCustomer) {
      return true;
    }
    Long customerId = customer.getCustomerId();
    return customerId != null && customerId.equals(requestCustomer.getCustomerId());
  }

  public Long getLoanId() {
    return loanId;
  }

  public LoanRequest getLoanRequest() {
    return loanRequest;
  }

  public Operator getOperator() {
    return operator;
  }

  public Customer getCustomer() {
    return customer;
  }

  public BigDecimal getPrincipalAmount() {
    return principalAmount;
  }

  public LocalDate getStartedAt() {
    return startedAt;
  }

  public CreditClassificationStatus getCreditClassification() {
    return creditClassification;
  }

  public List<Installment> getInstallments() {
    return installments;
  }
}
