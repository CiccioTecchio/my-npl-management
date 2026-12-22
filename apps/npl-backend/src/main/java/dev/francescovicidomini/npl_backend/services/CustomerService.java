package dev.francescovicidomini.npl_backend.services;

import java.util.List;
import org.springframework.stereotype.Service;

import dev.francescovicidomini.npl_backend.dtos.CustomerBankAccountResponse;
import dev.francescovicidomini.npl_backend.dtos.CustomerResponse;
import dev.francescovicidomini.npl_backend.repositories.BankAccountRepository;
import dev.francescovicidomini.npl_backend.repositories.CustomerRepository;

@Service
public class CustomerService {
  private final CustomerRepository customerRepository;
  private final BankAccountRepository bankAccountRepository;

  public CustomerService(CustomerRepository customerRepository, BankAccountRepository bankAccountRepository) {
    this.customerRepository = customerRepository;
    this.bankAccountRepository = bankAccountRepository;
  }

  public List<CustomerResponse> getAllCustomers() {
    return customerRepository.findAll().stream()
        .map(customer -> new CustomerResponse(customer.getTaxCode(),
            customer.getFirstName(), customer.getLastName(), customer.getDateOfBirth(),
            customer.getPlaceOfBirth(), customer.getMunicipalityOfResidence()))
        .toList();
  }

  public CustomerResponse getCustomerByTaxCode(String taxCode) {
    return customerRepository.findAll().stream()
        .filter(customer -> customer.getTaxCode().equals(taxCode))
        .findFirst()
        .map(customer -> new CustomerResponse(customer.getTaxCode(),
            customer.getFirstName(), customer.getLastName(), customer.getDateOfBirth(),
            customer.getPlaceOfBirth(), customer.getMunicipalityOfResidence()))
        .orElse(null);
  }

  public CustomerBankAccountResponse getCustomerBankAccountInformation(String taxCode) {
    return bankAccountRepository.findAccountInformationByTaxCode(taxCode).orElse(null);
  }
}
