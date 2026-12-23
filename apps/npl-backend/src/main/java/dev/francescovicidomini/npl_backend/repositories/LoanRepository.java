package dev.francescovicidomini.npl_backend.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import dev.francescovicidomini.npl_backend.models.Loan;
import dev.francescovicidomini.npl_backend.models.enums.CreditClassificationStatus;

public interface LoanRepository extends JpaRepository<Loan, Long> {

  @Query("""
        SELECT l
        FROM Loan l
        JOIN FETCH l.customer
        LEFT JOIN FETCH l.installments
      """)
  List<Loan> getLoans();

  @Query("""
        SELECT DISTINCT l
        FROM Loan l
        JOIN FETCH l.customer
        LEFT JOIN FETCH l.installments
        WHERE l.customer.taxCode = :taxCode
      """)
  List<Loan> getLoansAndRelativeInstallmentsByTaxCode(@Param("taxCode") String taxCode);

  @Query("""
        SELECT DISTINCT l
        FROM Loan l
        JOIN FETCH l.customer
        LEFT JOIN FETCH l.installments
        WHERE l.creditClassification = :ccStatus
      """)
  List<Loan> getLoansByCreditClassification(@Param("ccStatus") CreditClassificationStatus ccStatus);
}
