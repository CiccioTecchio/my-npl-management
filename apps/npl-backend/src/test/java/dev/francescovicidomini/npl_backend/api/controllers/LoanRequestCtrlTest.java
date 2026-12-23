package dev.francescovicidomini.npl_backend.api.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.json.JsonCompareMode;

import dev.francescovicidomini.npl_backend.dtos.LoanRequestResponse;
import dev.francescovicidomini.npl_backend.models.enums.LoanRequestStatus;
import dev.francescovicidomini.npl_backend.services.LoanRequestService;

class LoanRequestCtrlTest {
  private static final String PATH = "/api/loan-requests/{taxCode}";
  private static final String TAX_CODE = "FRRPLA82P30F205E";

  private final LoanRequestService service = mock(LoanRequestService.class);
  private final LoanRequestCtrl controller = new LoanRequestCtrl(service);

  @Test
  void getLoanRequestsByTaxCodeReturnsTheFullRequestHistoryAsJson() throws Exception {
    when(service.getLoanRequestsByTaxCode(TAX_CODE)).thenReturn(List.of(
        new LoanRequestResponse(7L, TAX_CODE, new BigDecimal("25000.00"),
            Instant.parse("2026-01-05T08:00:00Z"), LoanRequestStatus.REJECTED),
        new LoanRequestResponse(9L, TAX_CODE, new BigDecimal("7500.25"),
            Instant.parse("2026-03-05T08:30:00Z"), LoanRequestStatus.PENDING)));

    standaloneSetup(controller).build().perform(get(PATH, TAX_CODE))
        .andExpect(status().isOk())
        .andExpect(content().json("""
            [
              {
                "loanRequestId": 7, "taxCode": "FRRPLA82P30F205E", "requestedAmount": 25000.00,
                "submittedAt": "2026-01-05T08:00:00Z", "status": "REJECTED"
              },
              {
                "loanRequestId": 9, "taxCode": "FRRPLA82P30F205E", "requestedAmount": 7500.25,
                "submittedAt": "2026-03-05T08:30:00Z", "status": "PENDING"
              }
            ]
            """, JsonCompareMode.STRICT));
  }

  @Test
  void getLoanRequestsByTaxCodeReturnsNotFoundWithoutBodyWhenNoRequestsMatch() throws Exception {
    when(service.getLoanRequestsByTaxCode(TAX_CODE)).thenReturn(List.of());

    standaloneSetup(controller).build().perform(get(PATH, TAX_CODE))
        .andExpect(status().isNotFound())
        .andExpect(content().string(""));

    verify(service).getLoanRequestsByTaxCode(TAX_CODE);
  }

  @ParameterizedTest
  @NullAndEmptySource
  void getLoanRequestsByTaxCodeRejectsNullAndEmptyValues(String taxCode) {
    ResponseEntity<List<LoanRequestResponse>> response = controller.getLoanRequestsByTaxCode(taxCode);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertNull(response.getBody());
    verifyNoInteractions(service);
  }

  @ParameterizedTest
  @ValueSource(strings = { "FRRPLA82P30F205", "FRRPLA82P30F205EX", "fRRPLA82P30F205E",
      "FRRPLA82P30F205-", "FRRPLA82P30F205 " })
  void getLoanRequestsByTaxCodeRejectsMalformedPathValuesBeforeCallingTheService(String taxCode) throws Exception {
    standaloneSetup(controller).build().perform(get(PATH, taxCode))
        .andExpect(status().isBadRequest())
        .andExpect(content().string(""));

    verifyNoInteractions(service);
  }
}
