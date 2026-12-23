package dev.francescovicidomini.npl_backend.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import dev.francescovicidomini.npl_backend.models.LoanRequest;

public interface LoanRequestRepository extends JpaRepository<LoanRequest, Long> {

  @Query("""
      SELECT DISTINCT lr
      FROM LoanRequest lr
      JOIN FETCH lr.customer
      WHERE lr.customer.taxCode = :taxCode
      """)
  List<LoanRequest> getLoanRequestsByTaxCode(@Param("taxCode") String taxCode);

}
