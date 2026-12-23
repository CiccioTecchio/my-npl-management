package dev.francescovicidomini.npl_backend.dtos;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import dev.francescovicidomini.npl_backend.models.enums.InstallmentStatus;

public record InstallmentResponse(Long installmentId, BigDecimal amount, LocalDate dueDate, Instant paidAt,
    InstallmentStatus status) {

}
