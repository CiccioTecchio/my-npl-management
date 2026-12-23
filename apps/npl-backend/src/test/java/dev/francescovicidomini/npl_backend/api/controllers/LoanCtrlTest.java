package dev.francescovicidomini.npl_backend.api.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.json.JsonCompareMode;

import dev.francescovicidomini.npl_backend.dtos.InstallmentResponse;
import dev.francescovicidomini.npl_backend.dtos.LoanResponse;
import dev.francescovicidomini.npl_backend.models.enums.CreditClassificationStatus;
import dev.francescovicidomini.npl_backend.models.enums.InstallmentStatus;
import dev.francescovicidomini.npl_backend.services.LoanService;

class LoanCtrlTest {
  private static final String CLASSIFICATION_PATH = "/api/loans/credit-classification/{creditClassification}";
  private static final String TAX_CODE = "RSSLCU85C12H501Z";
  private static final LoanResponse NEW_LOAN = new LoanResponse(2L, TAX_CODE, new BigDecimal("8000.00"),
      LocalDate.of(2026, 3, 1), CreditClassificationStatus.PERFORMING, List.of());
  private static final LoanResponse OTHER_CUSTOMER_LOAN = new LoanResponse(3L, "BNCGLI90L64F205V",
      new BigDecimal("900.50"), LocalDate.of(2026, 1, 5), CreditClassificationStatus.UTP, List.of(
          new InstallmentResponse(12L, new BigDecimal("450.25"), LocalDate.of(2026, 2, 5),
              Instant.parse("2026-02-04T10:00:00Z"), InstallmentStatus.PAID),
          new InstallmentResponse(13L, new BigDecimal("450.25"), LocalDate.of(2026, 3, 5),
              null, InstallmentStatus.OVERDUE)));

  private final LoanService service = mock(LoanService.class);
  private final LoanCtrl controller = new LoanCtrl(service);

  @Test
  void getLoansReturnsLoansFromDifferentCustomers() {
    List<LoanResponse> loans = List.of(NEW_LOAN, OTHER_CUSTOMER_LOAN);
    when(service.getLoans()).thenReturn(loans);

    ResponseEntity<List<LoanResponse>> response = controller.getLoans();

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(loans, response.getBody());
  }

  @Test
  void getLoansReturnsThePortfolioJsonContractWithoutATaxCode() throws Exception {
    when(service.getLoans()).thenReturn(List.of(NEW_LOAN, OTHER_CUSTOMER_LOAN));
    String expected = new ClassPathResource("loans.json").getContentAsString(StandardCharsets.UTF_8);

    standaloneSetup(controller).build().perform(get("/api/loans"))
        .andExpect(status().isOk())
        .andExpect(content().json(expected, JsonCompareMode.STRICT));
  }

  @Test
  void getLoansReturnsNotFoundWithoutBodyWhenThePortfolioIsEmpty() throws Exception {
    when(service.getLoans()).thenReturn(List.of());

    standaloneSetup(controller).build().perform(get("/api/loans"))
        .andExpect(status().isNotFound())
        .andExpect(content().string(""));

    verify(service).getLoans();
  }

  @Test
  void returnsOkEvenWhenTheLoanHasNoInstallments() {
    when(service.getLoansAndRelativeInstallmentsByTaxCode(TAX_CODE)).thenReturn(List.of(NEW_LOAN));

    ResponseEntity<List<LoanResponse>> response = controller.getLoansAndRelativeInstallmentsByTaxCode(TAX_CODE);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(List.of(NEW_LOAN), response.getBody());
  }

  @Test
  void returnsNotFoundWithoutBodyWhenNoLoansMatch() {
    when(service.getLoansAndRelativeInstallmentsByTaxCode(TAX_CODE)).thenReturn(List.of());

    ResponseEntity<List<LoanResponse>> response = controller.getLoansAndRelativeInstallmentsByTaxCode(TAX_CODE);

    verify(service).getLoansAndRelativeInstallmentsByTaxCode(TAX_CODE);
    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertNull(response.getBody());
  }

  @Test
  void getLoansByTaxCodeReturnsTheExpectedJsonContract() throws Exception {
    LoanResponse loan = new LoanResponse(1L, TAX_CODE, new BigDecimal("1000.00"), LocalDate.of(2026, 1, 5),
        CreditClassificationStatus.UTP, List.of(
            new InstallmentResponse(10L, new BigDecimal("500.00"), LocalDate.of(2026, 2, 5),
                Instant.parse("2026-02-04T10:00:00Z"), InstallmentStatus.PAID),
            new InstallmentResponse(11L, new BigDecimal("500.00"), LocalDate.of(2026, 3, 5),
                null, InstallmentStatus.PENDING)));
    when(service.getLoansAndRelativeInstallmentsByTaxCode(TAX_CODE)).thenReturn(List.of(loan, NEW_LOAN));
    String expected = new ClassPathResource("loans-by-tax-code.json").getContentAsString(StandardCharsets.UTF_8);

    standaloneSetup(controller).build().perform(get("/api/loans/{taxCode}", TAX_CODE))
        .andExpect(status().isOk())
        .andExpect(content().json(expected, JsonCompareMode.STRICT));
  }

  @ParameterizedTest
  @EnumSource(CreditClassificationStatus.class)
  void getLoansByCreditClassificationReturnsMatchingLoansAndInstallments(CreditClassificationStatus classification)
      throws Exception {
    LoanResponse loan = new LoanResponse(3L, TAX_CODE, new BigDecimal("900.50"), LocalDate.of(2026, 1, 5),
        classification, OTHER_CUSTOMER_LOAN.payments());
    when(service.getLoansAndRelativeInstallmentsByCreditClassification(classification)).thenReturn(List.of(loan));

    standaloneSetup(controller).build().perform(get(CLASSIFICATION_PATH, classification.name()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1))
        .andExpect(jsonPath("$[0].loanId").value(3))
        .andExpect(jsonPath("$[0].creditClassification").value(classification.name()))
        .andExpect(jsonPath("$[0].payments[0].status").value("PAID"))
        .andExpect(jsonPath("$[0].payments[1].status").value("OVERDUE"));
  }

  @Test
  void getLoansByCreditClassificationReturnsNotFoundWithoutBodyWhenNoLoansMatch() throws Exception {
    when(service.getLoansAndRelativeInstallmentsByCreditClassification(CreditClassificationStatus.UTP))
        .thenReturn(List.of());

    standaloneSetup(controller).build().perform(get(CLASSIFICATION_PATH, "UTP"))
        .andExpect(status().isNotFound())
        .andExpect(content().string(""));

    verify(service).getLoansAndRelativeInstallmentsByCreditClassification(CreditClassificationStatus.UTP);
  }

  @ParameterizedTest
  @ValueSource(strings = { "UNKNOWN", "utp" })
  void getLoansByCreditClassificationRejectsInvalidPathValues(String value) throws Exception {
    standaloneSetup(controller).build().perform(get(CLASSIFICATION_PATH, value))
        .andExpect(status().isBadRequest());

    verifyNoInteractions(service);
  }

  @Test
  void getLoansByCreditClassificationRejectsNullWithoutCallingTheService() {
    ResponseEntity<List<LoanResponse>> response = controller.getLoansAndRelativeInstallmentsByCreditClassification(null);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertNull(response.getBody());
    verifyNoInteractions(service);
  }
}
