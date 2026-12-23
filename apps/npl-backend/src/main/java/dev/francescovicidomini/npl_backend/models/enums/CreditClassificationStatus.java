package dev.francescovicidomini.npl_backend.models.enums;

public enum CreditClassificationStatus {
  PERFORMING,
  PAST_DUE,
  UTP, // Unlikely to pay.
  BAD_LOAN
}
