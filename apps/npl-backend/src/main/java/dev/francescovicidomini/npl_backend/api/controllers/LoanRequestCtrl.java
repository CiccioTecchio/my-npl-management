package dev.francescovicidomini.npl_backend.api.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.francescovicidomini.npl_backend.dtos.LoanRequestResponse;
import dev.francescovicidomini.npl_backend.services.LoanRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Loan Request", description = "Endpoints for managing loan requests")
@RestController
@RequestMapping("/api/loan-requests")
public class LoanRequestCtrl {

  private final LoanRequestService loanRequestService;

  public LoanRequestCtrl(LoanRequestService loanRequestService) {
    this.loanRequestService = loanRequestService;
  }

  @Operation(summary = "List all loan requests for a customer", description = "Retrieve a list of all loan requests of a customer by their tax code")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved all loan requests for the customer")
  @ApiResponse(responseCode = "400", description = "Invalid tax code")
  @ApiResponse(responseCode = "404", description = "Loan requests for the customer not found")
  @GetMapping("/{taxCode}")
  public ResponseEntity<List<LoanRequestResponse>> getLoanRequestsByTaxCode(@PathVariable String taxCode) {
    switch (taxCode) {
      case null -> {
        return ResponseEntity.badRequest().build();
      }
      case "" -> {
        return ResponseEntity.badRequest().build();
      }
      default -> {
        if (taxCode.length() != 16 || !taxCode.matches("[A-Z0-9]+")) {
          return ResponseEntity.badRequest().build();
        }
      }
    }
    List<LoanRequestResponse> loanRequests = loanRequestService.getLoanRequestsByTaxCode(taxCode);
    if (loanRequests.isEmpty()) {
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(loanRequests);
  }

}
