package dev.francescovicidomini.npl_backend.api.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.francescovicidomini.npl_backend.dtos.CustomerBankAccountResponse;
import dev.francescovicidomini.npl_backend.dtos.CustomerResponse;
import dev.francescovicidomini.npl_backend.services.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PathVariable;

@Tag(name = "Customer", description = "Endpoints for managing customers")
@RestController
@RequestMapping("/api/customers")
public class CustomerCtrl {
  private final CustomerService customerService;

  public CustomerCtrl(CustomerService customerService) {
    this.customerService = customerService;
  }

  @Operation(summary = "Get all customers", description = "Retrieve a list of all customers")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved list of customers")
  @ApiResponse(responseCode = "500", description = "Internal server error")
  @ApiResponse(responseCode = "404", description = "No customers found")
  @GetMapping
  public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
    List<CustomerResponse> customers = customerService.getAllCustomers();
    if (customers.isEmpty()) {
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(customers);
  }

  @Operation(summary = "Get customer by tax code", description = "Retrieve a customer by their tax code")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved customer")
  @ApiResponse(responseCode = "404", description = "Customer not found")
  @GetMapping("/{taxCode}")
  public ResponseEntity<CustomerResponse> getCustomerByTaxCode(@PathVariable String taxCode) {
    CustomerResponse customer = customerService.getCustomerByTaxCode(taxCode);
    if (customer == null) {
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(customer);
  }

  @Operation(summary = "Get customer bank account information", description = "Retrieve a customer's bank account information by their tax code")
  @ApiResponse(responseCode = "200", description = "Successfully retrieved customer bank account information")
  @ApiResponse(responseCode = "404", description = "Customer bank account information not found")
  @GetMapping("/{taxCode}/bank-account")
  public ResponseEntity<CustomerBankAccountResponse> getCustomerBankAccountInformation(@PathVariable String taxCode) {
    CustomerBankAccountResponse bankAccountInfo = customerService.getCustomerBankAccountInformation(taxCode);
    if (bankAccountInfo == null) {
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok(bankAccountInfo);
  }
}
