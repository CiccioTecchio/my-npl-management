package dev.francescovicidomini.npl_backend.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CustomerBankAccountResponse(String iban, String taxCode, String firstName, String lastName,
    BigDecimal balance, LocalDate openedAt) {
}
