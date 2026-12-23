package dev.francescovicidomini.npl_backend.services;

import java.util.List;

import org.springframework.stereotype.Service;

import dev.francescovicidomini.npl_backend.dtos.InstallmentResponse;
import dev.francescovicidomini.npl_backend.dtos.LoanResponse;
import dev.francescovicidomini.npl_backend.repositories.LoanRepository;

@Service
public class LoanService {
  private final LoanRepository loanRepository;

  public LoanService(LoanRepository loanRepository) {
    this.loanRepository = loanRepository;
  }

  public List<LoanResponse> getLoansAndRelativeInstallmentsByTaxCode(String taxCode) {
    return loanRepository.getLoansAndRelativeInstallmentsByTaxCode(taxCode).stream()
        .map(loan -> new LoanResponse(loan.getLoanId(), loan.getCustomer().getTaxCode(), loan.getPrincipalAmount(),
            loan.getStartedAt(), loan.getCreditClassification(),
            loan.getInstallments().stream()
                .map(installment -> new InstallmentResponse(installment.getInstallmentId(), installment.getAmount(),
                    installment.getDueDate(),
                    installment.getPaidAt(), installment.getStatus()))
                .toList()))
        .toList();
  }
}
