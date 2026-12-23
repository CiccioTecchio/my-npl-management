package dev.francescovicidomini.npl_backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import dev.francescovicidomini.npl_backend.dtos.LoanRequestResponse;
import dev.francescovicidomini.npl_backend.models.Customer;
import dev.francescovicidomini.npl_backend.models.LoanRequest;
import dev.francescovicidomini.npl_backend.models.enums.LoanRequestStatus;
import dev.francescovicidomini.npl_backend.repositories.LoanRequestRepository;

class LoanRequestServiceTest {
  private static final String TAX_CODE = "FRRPLA82P30F205E";

  private final LoanRequestRepository repository = mock(LoanRequestRepository.class);
  private final LoanRequestService service = new LoanRequestService(repository);

  @Test
  void getLoanRequestsByTaxCodeMapsAllFieldsAndPreservesRequestsInEveryStatus() {
    Customer customer = mock(Customer.class);
    when(customer.getTaxCode()).thenReturn(TAX_CODE);
    Instant first = Instant.parse("2026-01-05T08:00:00Z");
    Instant second = Instant.parse("2026-02-05T08:15:00Z");
    Instant third = Instant.parse("2026-03-05T08:30:00Z");
    List<LoanRequest> requests = List.of(
        request(7L, customer, "25000.00", first, LoanRequestStatus.REJECTED),
        request(8L, customer, "5000.50", second, LoanRequestStatus.APPROVED),
        request(9L, customer, "7500.25", third, LoanRequestStatus.PENDING));
    when(repository.getLoanRequestsByTaxCode(TAX_CODE)).thenReturn(requests);

    List<LoanRequestResponse> result = service.getLoanRequestsByTaxCode(TAX_CODE);

    assertEquals(List.of(
        new LoanRequestResponse(7L, TAX_CODE, new BigDecimal("25000.00"), first, LoanRequestStatus.REJECTED),
        new LoanRequestResponse(8L, TAX_CODE, new BigDecimal("5000.50"), second, LoanRequestStatus.APPROVED),
        new LoanRequestResponse(9L, TAX_CODE, new BigDecimal("7500.25"), third, LoanRequestStatus.PENDING)), result);
  }

  @Test
  void getLoanRequestsByTaxCodeReturnsAnEmptyListWhenNoRequestsMatch() {
    when(repository.getLoanRequestsByTaxCode(TAX_CODE)).thenReturn(List.of());

    assertEquals(List.of(), service.getLoanRequestsByTaxCode(TAX_CODE));
    verify(repository).getLoanRequestsByTaxCode(TAX_CODE);
  }

  private LoanRequest request(long id, Customer customer, String amount, Instant submittedAt, LoanRequestStatus status) {
    LoanRequest request = mock(LoanRequest.class);
    when(request.getLoanRequestId()).thenReturn(id);
    when(request.getCustomer()).thenReturn(customer);
    when(request.getRequestedAmount()).thenReturn(new BigDecimal(amount));
    when(request.getSubmittedAt()).thenReturn(submittedAt);
    when(request.getStatus()).thenReturn(status);
    return request;
  }
}
