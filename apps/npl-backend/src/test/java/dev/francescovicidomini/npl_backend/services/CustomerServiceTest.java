package dev.francescovicidomini.npl_backend.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import dev.francescovicidomini.npl_backend.dtos.CustomerBankAccountResponse;
import dev.francescovicidomini.npl_backend.dtos.CustomerResponse;
import dev.francescovicidomini.npl_backend.models.Customer;
import dev.francescovicidomini.npl_backend.repositories.BankAccountRepository;
import dev.francescovicidomini.npl_backend.repositories.CustomerRepository;

class CustomerServiceTest {
  private static final String MARIO_TAX_CODE = "RSSMRA80A01H501U";
  private static final String LAURA_TAX_CODE = "BNCLRA85B41F205X";
  private static final LocalDate MARIO_DATE_OF_BIRTH = LocalDate.of(1980, 1, 1);
  private static final CustomerResponse MARIO_RESPONSE = new CustomerResponse(
      MARIO_TAX_CODE, "Mario", "Rossi", MARIO_DATE_OF_BIRTH, "Rome", "Milan");

  private final CustomerRepository customerRepository = mock(CustomerRepository.class);
  private final BankAccountRepository bankAccountRepository = mock(BankAccountRepository.class);
  private final CustomerService service = new CustomerService(customerRepository, bankAccountRepository);

  @Test
  void getAllCustomersMapsEveryProfileFieldToTheResponse() {
    Customer mario = marioRossi();
    when(customerRepository.findAll()).thenReturn(List.of(mario));

    assertEquals(List.of(MARIO_RESPONSE), service.getAllCustomers());
  }

  @Test
  void getAllCustomersReturnsEmptyListWhenRepositoryIsEmpty() {
    when(customerRepository.findAll()).thenReturn(List.of());

    assertEquals(List.of(), service.getAllCustomers());
  }

  @Test
  void getCustomerByTaxCodeSkipsOtherCustomersAndMapsTheMatch() {
    Customer laura = mock(Customer.class);
    when(laura.getTaxCode()).thenReturn(LAURA_TAX_CODE);
    Customer mario = marioRossi();
    when(customerRepository.findAll()).thenReturn(List.of(laura, mario));

    assertEquals(MARIO_RESPONSE, service.getCustomerByTaxCode(MARIO_TAX_CODE));
  }

  @Test
  void getCustomerByTaxCodeReturnsNullWhenNoCustomerMatches() {
    Customer customer = mock(Customer.class);
    when(customer.getTaxCode()).thenReturn(MARIO_TAX_CODE);
    when(customerRepository.findAll()).thenReturn(List.of(customer));

    assertNull(service.getCustomerByTaxCode(LAURA_TAX_CODE));
  }

  @Test
  void getCustomerBankAccountInformationReturnsMatchingAccountWithZeroBalance() {
    CustomerBankAccountResponse account = new CustomerBankAccountResponse(
        "IT17S0306953421906396063334", MARIO_TAX_CODE, "Mario", "Rossi",
        new BigDecimal("0.00"), LocalDate.of(2021, 6, 15));
    when(bankAccountRepository.findAccountInformationByTaxCode(MARIO_TAX_CODE)).thenReturn(Optional.of(account));

    assertEquals(account, service.getCustomerBankAccountInformation(MARIO_TAX_CODE));
  }

  @Test
  void getCustomerBankAccountInformationReturnsNullWhenNoAccountMatches() {
    when(bankAccountRepository.findAccountInformationByTaxCode(LAURA_TAX_CODE)).thenReturn(Optional.empty());

    assertNull(service.getCustomerBankAccountInformation(LAURA_TAX_CODE));
  }

  private Customer marioRossi() {
    Customer customer = mock(Customer.class);
    when(customer.getTaxCode()).thenReturn(MARIO_TAX_CODE);
    when(customer.getFirstName()).thenReturn("Mario");
    when(customer.getLastName()).thenReturn("Rossi");
    when(customer.getDateOfBirth()).thenReturn(MARIO_DATE_OF_BIRTH);
    when(customer.getPlaceOfBirth()).thenReturn("Rome");
    when(customer.getMunicipalityOfResidence()).thenReturn("Milan");
    return customer;
  }
}
