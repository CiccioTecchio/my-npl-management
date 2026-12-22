package dev.francescovicidomini.npl_backend.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import dev.francescovicidomini.npl_backend.dtos.CustomerBankAccountResponse;
import dev.francescovicidomini.npl_backend.models.BankAccount;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {

  @Query("""
          SELECT new dev.francescovicidomini.npl_backend.dtos.CustomerBankAccountResponse(
              account.iban, customer.taxCode, customer.firstName, customer.lastName,
              account.balance, account.openedAt)
          FROM BankAccount account JOIN account.customer customer
          WHERE customer.taxCode = :taxCode
      """)
  Optional<CustomerBankAccountResponse> findAccountInformationByTaxCode(@Param("taxCode") String taxCode);
}
