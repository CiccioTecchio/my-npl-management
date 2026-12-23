package dev.francescovicidomini.npl_backend.api.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.francescovicidomini.npl_backend.dtos.LoanResponse;
import dev.francescovicidomini.npl_backend.models.enums.CreditClassificationStatus;
import dev.francescovicidomini.npl_backend.services.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Loan", description = "Endpoints for managing loans")
@RestController
@RequestMapping("/api/loans")
public class LoanCtrl {

  private final LoanService loanService;

  public LoanCtrl(LoanService loanService) {
    this.loanService = loanService;
  }

  @Operation(summary = "Get all loans", description = "Retrieve a list of all loans")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved all loans")
  @ApiResponse(responseCode = "404", description = "Loans not found")
  @GetMapping
  public ResponseEntity<List<LoanResponse>> getLoans() {
    List<LoanResponse> loans = loanService.getLoans();
    if (loans.isEmpty()) {
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(loans);
  }

  @Operation(summary = "Get customer loans and relative installments", description = "Retrieve a list of loans and relative installments associated with a customer by their tax code")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved customer loans and relative installments")
  @ApiResponse(responseCode = "404", description = "Customer loans and relative installments not found")
  @GetMapping("/{taxCode}")
  public ResponseEntity<List<LoanResponse>> getLoansAndRelativeInstallmentsByTaxCode(@PathVariable String taxCode) {
    List<LoanResponse> loans = loanService.getLoansAndRelativeInstallmentsByTaxCode(taxCode);
    if (loans.isEmpty()) {
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(loans);
  }

  @Operation(summary = "Get loans and relative installments by credit classification", description = "Retrieve a list of loans and relative installments associated with a customer by their tax code and credit classification")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved loans and relative installments by credit classification")
  @ApiResponse(responseCode = "404", description = "Loans and relative installments by credit classification not found")
  @ApiResponse(responseCode = "400", description = "Invalid credit classification status")
  @GetMapping("/credit-classification/{creditClassification}")
  public ResponseEntity<List<LoanResponse>> getLoansAndRelativeInstallmentsByCreditClassification(
      @PathVariable CreditClassificationStatus creditClassification) {
    if (creditClassification == null) {
      return ResponseEntity.badRequest().build();
    }
    List<LoanResponse> loans = loanService.getLoansAndRelativeInstallmentsByCreditClassification(creditClassification);
    if (loans.isEmpty()) {
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(loans);
  }

}
