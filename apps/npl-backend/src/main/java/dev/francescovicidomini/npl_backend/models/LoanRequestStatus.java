package dev.francescovicidomini.npl_backend.models;

public enum LoanRequestStatus {
  PENDING,  // The request is awaiting a decision.
  APPROVED, // The request has been approved.
  REJECTED  // The request has been rejected.
}
