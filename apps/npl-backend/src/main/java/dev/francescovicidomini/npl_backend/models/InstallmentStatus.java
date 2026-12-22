package dev.francescovicidomini.npl_backend.models;

public enum InstallmentStatus {
  PENDING,   // Unpaid and due today or later.
  OVERDUE,   // Unpaid and overdue by 1 to 90 days.
  UNPAID,    // Unpaid and overdue by more than 90 days; requires review.
  PAID,      // Paid on or before the due date.
  PAID_LATE  // Paid after the due date.
}
