package dev.francescovicidomini.npl_backend.services;

import java.util.List;

import org.springframework.stereotype.Service;

import dev.francescovicidomini.npl_backend.dtos.LoanRequestResponse;
import dev.francescovicidomini.npl_backend.repositories.LoanRequestRepository;

@Service
public class LoanRequestService {
  private final LoanRequestRepository loanRequestRepository;

  public LoanRequestService(LoanRequestRepository loanRequestRepository) {
    this.loanRequestRepository = loanRequestRepository;
  }

  public List<LoanRequestResponse> getLoanRequestsByTaxCode(String taxCode) {
    return loanRequestRepository.getLoanRequestsByTaxCode(taxCode).stream()
        .map(loanRequest -> new LoanRequestResponse(
            loanRequest.getLoanRequestId(),
            loanRequest.getCustomer().getTaxCode(),
            loanRequest.getRequestedAmount(),
            loanRequest.getSubmittedAt(),
            loanRequest.getStatus()))
        .toList();
  }
}
