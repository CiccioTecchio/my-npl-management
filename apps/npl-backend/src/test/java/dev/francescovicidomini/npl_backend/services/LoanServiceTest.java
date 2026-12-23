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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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
  void getLoansMapsEachLoanWithItsOwnCustomerAndInstallments() {
    String otherTaxCode = "BNCGLI90L64F205V";
    Loan first = loan(9L, TAX_CODE, "8000.00", LocalDate.of(2026, 3, 1), CreditClassificationStatus.PERFORMING);
    when(first.getInstallments()).thenReturn(List.of());
    Loan second = loan(3L, otherTaxCode, "450.25", LocalDate.of(2026, 1, 5), CreditClassificationStatus.UTP);
    Installment overdue = new Installment();
    overdue.setInstallmentId(13L);
    overdue.setAmount(new BigDecimal("450.25"));
    overdue.setDueDate(LocalDate.of(2026, 2, 5));
    overdue.setStatus(InstallmentStatus.OVERDUE);
    when(second.getInstallments()).thenReturn(List.of(overdue));
    when(repository.getLoans()).thenReturn(List.of(first, second));

    List<LoanResponse> result = service.getLoans();

    assertEquals(List.of(
        new LoanResponse(9L, TAX_CODE, new BigDecimal("8000.00"), LocalDate.of(2026, 3, 1),
            CreditClassificationStatus.PERFORMING, List.of()),
        new LoanResponse(3L, otherTaxCode, new BigDecimal("450.25"), LocalDate.of(2026, 1, 5),
            CreditClassificationStatus.UTP, List.of(
                new InstallmentResponse(13L, new BigDecimal("450.25"), LocalDate.of(2026, 2, 5),
                    null, InstallmentStatus.OVERDUE)))), result);
  }

  @Test
  void getLoansReturnsAnEmptyListWhenThePortfolioIsEmpty() {
    when(repository.getLoans()).thenReturn(List.of());

    assertEquals(List.of(), service.getLoans());
    verify(repository).getLoans();
  }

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

    Loan existing = loan(7L, TAX_CODE, "1000.00", LocalDate.of(2026, 1, 1), CreditClassificationStatus.PAST_DUE);
    when(existing.getInstallments()).thenReturn(List.of(paid, unpaid));
    Loan newLoan = loan(9L, TAX_CODE, "8000.00", LocalDate.of(2026, 7, 1), CreditClassificationStatus.PERFORMING);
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

  @ParameterizedTest
  @CsvSource({ "PERFORMING, 1", "PAST_DUE, 2", "UTP, 3", "BAD_LOAN, 4" })
  void getLoansByCreditClassificationDistinguishesAllClassesForTheSameCustomer(
      CreditClassificationStatus classification, long expectedLoanId) {
    LocalDate start = LocalDate.of(2026, 1, 5);
    List<Loan> loans = List.of(
        loan(1L, TAX_CODE, "500.00", start, CreditClassificationStatus.PERFORMING),
        loan(2L, TAX_CODE, "500.00", start, CreditClassificationStatus.PAST_DUE),
        loan(3L, TAX_CODE, "500.00", start, CreditClassificationStatus.UTP),
        loan(4L, TAX_CODE, "500.00", start, CreditClassificationStatus.BAD_LOAN));
    when(repository.findAll()).thenReturn(loans);

    List<LoanResponse> result = service.getLoansAndRelativeInstallmentsByCreditClassification(classification);

    assertEquals(List.of(new LoanResponse(expectedLoanId, TAX_CODE, new BigDecimal("500.00"), start,
        classification, List.of())), result);
  }

  @Test
  void getLoansByCreditClassificationKeepsOnlyMatchingLoansAndTheirOwnInstallments() {
    String otherTaxCode = "BNCGLI90L64F205V";
    LocalDate start = LocalDate.of(2026, 1, 5);
    Loan first = loan(1L, TAX_CODE, "450.25", start, CreditClassificationStatus.UTP);
    Loan excluded = loan(2L, TAX_CODE, "1200.00", start, CreditClassificationStatus.BAD_LOAN);
    Loan second = loan(3L, otherTaxCode, "8000.00", start, CreditClassificationStatus.UTP);
    Installment paid = new Installment();
    paid.setInstallmentId(12L);
    paid.setAmount(new BigDecimal("450.25"));
    paid.setDueDate(LocalDate.of(2026, 2, 5));
    paid.setPaidAt(Instant.parse("2026-02-04T10:00:00Z"));
    paid.setStatus(InstallmentStatus.PAID);
    when(first.getInstallments()).thenReturn(List.of(paid));
    when(second.getInstallments()).thenReturn(List.of());
    when(repository.findAll()).thenReturn(List.of(first, excluded, second));

    List<LoanResponse> result = service.getLoansAndRelativeInstallmentsByCreditClassification(
        CreditClassificationStatus.UTP);

    assertEquals(List.of(
        new LoanResponse(1L, TAX_CODE, new BigDecimal("450.25"), start, CreditClassificationStatus.UTP,
            List.of(new InstallmentResponse(12L, new BigDecimal("450.25"), LocalDate.of(2026, 2, 5),
                Instant.parse("2026-02-04T10:00:00Z"), InstallmentStatus.PAID))),
        new LoanResponse(3L, otherTaxCode, new BigDecimal("8000.00"), start, CreditClassificationStatus.UTP,
            List.of())), result);
  }

  @Test
  void getLoansByCreditClassificationReturnsAnEmptyListWhenOnlyOtherClassificationsExist() {
    Loan loan = loan(1L, TAX_CODE, "500.00", LocalDate.of(2026, 1, 5), CreditClassificationStatus.UTP);
    when(repository.findAll()).thenReturn(List.of(loan));

    assertEquals(List.of(), service.getLoansAndRelativeInstallmentsByCreditClassification(
        CreditClassificationStatus.PAST_DUE));
  }

  @Test
  void getLoansByCreditClassificationReturnsAnEmptyListWhenThePortfolioIsEmpty() {
    when(repository.findAll()).thenReturn(List.of());

    assertEquals(List.of(), service.getLoansAndRelativeInstallmentsByCreditClassification(
        CreditClassificationStatus.PERFORMING));
  }

  private Loan loan(long id, String taxCode, String amount, LocalDate start, CreditClassificationStatus classification) {
    Customer customer = mock(Customer.class);
    when(customer.getTaxCode()).thenReturn(taxCode);
    Loan loan = mock(Loan.class);
    when(loan.getLoanId()).thenReturn(id);
    when(loan.getCustomer()).thenReturn(customer);
    when(loan.getPrincipalAmount()).thenReturn(new BigDecimal(amount));
    when(loan.getStartedAt()).thenReturn(start);
    when(loan.getCreditClassification()).thenReturn(classification);
    return loan;
  }
}
