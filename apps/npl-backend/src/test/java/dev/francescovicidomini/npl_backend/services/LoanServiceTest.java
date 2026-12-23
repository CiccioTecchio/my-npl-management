package dev.francescovicidomini.npl_backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import dev.francescovicidomini.npl_backend.dtos.InstallmentResponse;
import dev.francescovicidomini.npl_backend.dtos.LoanResponse;
import dev.francescovicidomini.npl_backend.models.Customer;
import dev.francescovicidomini.npl_backend.models.Installment;
import dev.francescovicidomini.npl_backend.models.Loan;
import dev.francescovicidomini.npl_backend.models.enums.CreditClassificationStatus;
import dev.francescovicidomini.npl_backend.models.enums.InstallmentStatus;
import dev.francescovicidomini.npl_backend.repositories.LoanRepository;

class LoanServiceTest {
  private static final String TAX_CODE = "RSSLCU85C12H501Z";

  private final LoanRepository repository = mock(LoanRepository.class);
  private final LoanService service = new LoanService(repository);

  @Test
  void mapsEveryLoanAndKeepsInstallmentsWithTheirOwnLoanInRepositoryOrder() {
    Installment paid = new Installment();
    paid.setInstallmentId(10L);
    paid.setAmount(new BigDecimal("450.25"));
    paid.setDueDate(LocalDate.of(2026, 2, 1));
    paid.setPaidAt(Instant.parse("2026-02-03T11:00:00Z"));
    paid.setStatus(InstallmentStatus.PAID_LATE);

    Installment unpaid = new Installment();
    unpaid.setInstallmentId(11L);
    unpaid.setAmount(new BigDecimal("549.75"));
    unpaid.setDueDate(LocalDate.of(2026, 3, 1));
    unpaid.setStatus(InstallmentStatus.UNPAID);

    Loan existing = loan(7L, "1000.00", LocalDate.of(2026, 1, 1), CreditClassificationStatus.PAST_DUE);
    when(existing.getInstallments()).thenReturn(List.of(paid, unpaid));
    Loan newLoan = loan(9L, "8000.00", LocalDate.of(2026, 7, 1), CreditClassificationStatus.PERFORMING);
    when(newLoan.getInstallments()).thenReturn(List.of());
    when(repository.getLoansAndRelativeInstallmentsByTaxCode(TAX_CODE)).thenReturn(List.of(existing, newLoan));

    List<LoanResponse> result = service.getLoansAndRelativeInstallmentsByTaxCode(TAX_CODE);

    assertEquals(List.of(
        new LoanResponse(7L, TAX_CODE, new BigDecimal("1000.00"), LocalDate.of(2026, 1, 1),
            CreditClassificationStatus.PAST_DUE, List.of(
                new InstallmentResponse(10L, new BigDecimal("450.25"), LocalDate.of(2026, 2, 1),
                    Instant.parse("2026-02-03T11:00:00Z"), InstallmentStatus.PAID_LATE),
                new InstallmentResponse(11L, new BigDecimal("549.75"), LocalDate.of(2026, 3, 1),
                    null, InstallmentStatus.UNPAID))),
        new LoanResponse(9L, TAX_CODE, new BigDecimal("8000.00"), LocalDate.of(2026, 7, 1),
            CreditClassificationStatus.PERFORMING, List.of())), result);
  }

  @Test
  void returnsAnEmptyListWhenTheRepositoryFindsNoLoans() {
    when(repository.getLoansAndRelativeInstallmentsByTaxCode(TAX_CODE)).thenReturn(List.of());

    assertEquals(List.of(), service.getLoansAndRelativeInstallmentsByTaxCode(TAX_CODE));
    verify(repository).getLoansAndRelativeInstallmentsByTaxCode(TAX_CODE);
  }

  private Loan loan(long id, String amount, LocalDate start, CreditClassificationStatus classification) {
    Customer customer = mock(Customer.class);
    when(customer.getTaxCode()).thenReturn(TAX_CODE);
    Loan loan = mock(Loan.class);
    when(loan.getLoanId()).thenReturn(id);
    when(loan.getCustomer()).thenReturn(customer);
    when(loan.getPrincipalAmount()).thenReturn(new BigDecimal(amount));
    when(loan.getStartedAt()).thenReturn(start);
    when(loan.getCreditClassification()).thenReturn(classification);
    return loan;
  }
}
