package dev.francescovicidomini.npl_backend.api.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import dev.francescovicidomini.npl_backend.dtos.CustomerBankAccountResponse;
import dev.francescovicidomini.npl_backend.dtos.CustomerResponse;
import dev.francescovicidomini.npl_backend.services.CustomerService;

class CustomerCtrlTest {
  private static final CustomerResponse MARIO_ROSSI = new CustomerResponse(
      "RSSMRA80A01H501U", "Mario", "Rossi", LocalDate.of(1980, 1, 1), "Rome", "Rome");

  private final CustomerService customerService = mock(CustomerService.class);
  private final CustomerCtrl controller = new CustomerCtrl(customerService);

  @Test
  void getAllCustomersReturnsOkWithCustomers() {
    List<CustomerResponse> customers = List.of(
        MARIO_ROSSI,
        new CustomerResponse("BNCLRA85B41F205X", "Laura", "Bianchi",
            LocalDate.of(1985, 2, 1), "Milan", "Monza"));
    when(customerService.getAllCustomers()).thenReturn(customers);

    ResponseEntity<List<CustomerResponse>> response = controller.getAllCustomers();

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(customers, response.getBody());
  }

  @Test
  void getAllCustomersReturnsNotFoundWithoutBodyWhenListIsEmpty() {
    when(customerService.getAllCustomers()).thenReturn(List.of());

    ResponseEntity<List<CustomerResponse>> response = controller.getAllCustomers();

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertNull(response.getBody());
  }

  @Test
  void getCustomerByTaxCodeReturnsOkWithMatchingCustomer() {
    String taxCode = MARIO_ROSSI.taxCode();
    when(customerService.getCustomerByTaxCode(taxCode)).thenReturn(MARIO_ROSSI);

    ResponseEntity<CustomerResponse> response = controller.getCustomerByTaxCode(taxCode);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(MARIO_ROSSI, response.getBody());
  }

  @Test
  void getCustomerByTaxCodeReturnsNotFoundWithoutBodyWhenCustomerIsMissing() {
    String taxCode = "BNCLRA85B41F205X";
    when(customerService.getCustomerByTaxCode(taxCode)).thenReturn(null);

    ResponseEntity<CustomerResponse> response = controller.getCustomerByTaxCode(taxCode);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertNull(response.getBody());
  }

  @Test
  void getCustomerBankAccountInformationReturnsOkWithAccount() {
    String taxCode = MARIO_ROSSI.taxCode();
    CustomerBankAccountResponse account = new CustomerBankAccountResponse(
        "IT17S0306953421906396063334", taxCode, "Mario", "Rossi",
        new BigDecimal("178.00"), LocalDate.of(2021, 6, 15));
    when(customerService.getCustomerBankAccountInformation(taxCode)).thenReturn(account);

    ResponseEntity<CustomerBankAccountResponse> response = controller.getCustomerBankAccountInformation(taxCode);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(account, response.getBody());
  }

  @Test
  void getCustomerBankAccountInformationReturnsNotFoundWithoutBodyWhenAccountIsMissing() {
    String taxCode = MARIO_ROSSI.taxCode();
    when(customerService.getCustomerBankAccountInformation(taxCode)).thenReturn(null);

    ResponseEntity<CustomerBankAccountResponse> response = controller.getCustomerBankAccountInformation(taxCode);

    assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    assertNull(response.getBody());
  }
}
