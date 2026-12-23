package dev.francescovicidomini.npl_backend.models;

import java.time.Instant;
import java.time.LocalDate;

import dev.francescovicidomini.npl_backend.models.enums.InstallmentStatus;

import java.math.BigDecimal;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "installment")
public class Installment {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long installmentId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "loan_id", nullable = false)
  private Loan loan;

  @Column(nullable = false, precision = 19, scale = 2)
  @NotNull
  @Positive
  private BigDecimal amount;

  @Column(nullable = false)
  private LocalDate dueDate;

  @Column(name = "paid_at")
  private Instant paidAt;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private InstallmentStatus status;

  public Installment() {
  }

  public Long getInstallmentId() {
    return installmentId;
  }

  public Loan getLoan() {
    return loan;
  }

  public BigDecimal getAmount() {
    return amount;
  }

  public LocalDate getDueDate() {
    return dueDate;
  }

  public Instant getPaidAt() {
    return paidAt;
  }

  public InstallmentStatus getStatus() {
    return status;
  }

  public void setInstallmentId(Long installmentId) {
    this.installmentId = installmentId;
  }

  public void setLoan(Loan loan) {
    this.loan = loan;
  }

  public void setAmount(BigDecimal amount) {
    this.amount = amount;
  }

  public void setDueDate(LocalDate dueDate) {
    this.dueDate = dueDate;
  }

  public void setPaidAt(Instant paidAt) {
    this.paidAt = paidAt;
  }

  public void setStatus(InstallmentStatus status) {
    this.status = status;
  }
}
