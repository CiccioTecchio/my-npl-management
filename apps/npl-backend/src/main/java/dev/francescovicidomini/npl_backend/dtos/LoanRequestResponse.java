package dev.francescovicidomini.npl_backend.dtos;

import java.math.BigDecimal;
import java.time.Instant;

import dev.francescovicidomini.npl_backend.models.enums.LoanRequestStatus;

public record LoanRequestResponse(Long loanRequestId, String taxCode, BigDecimal requestedAmount, Instant submittedAt,
    LoanRequestStatus status) {
}
