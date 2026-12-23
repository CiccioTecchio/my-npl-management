package dev.francescovicidomini.npl_backend.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import dev.francescovicidomini.npl_backend.models.enums.CreditClassificationStatus;

public record LoanResponse(Long loanId, String taxCode, BigDecimal principalAmount, LocalDate startedAt,
    CreditClassificationStatus creditClassification, List<InstallmentResponse> payments) {

}
