package dev.francescovicidomini.npl_backend.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class ModelValidationTest {
  private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

  @Test
  void amountsMustBePositiveAndBalanceMayBeZero() {
    assertTrue(validator.validateValue(Loan.class, "principalAmount", new BigDecimal("0.01")).isEmpty());
    assertFalse(validator.validateValue(Loan.class, "principalAmount", BigDecimal.ZERO).isEmpty());
    assertFalse(validator.validateValue(LoanRequest.class, "requestedAmount", new BigDecimal("-1")).isEmpty());
    assertFalse(validator.validateValue(Installment.class, "amount", null).isEmpty());
    assertTrue(validator.validateValue(BankAccount.class, "balance", BigDecimal.ZERO).isEmpty());
    assertFalse(validator.validateValue(BankAccount.class, "balance", new BigDecimal("-0.01")).isEmpty());
  }

  @Test
  void taxCodeMustMatchDatabaseFormat() {
    assertTrue(validator.validateValue(Customer.class, "taxCode", "RSSLCU85C12H501Z").isEmpty());
    assertFalse(validator.validateValue(Customer.class, "taxCode", "rssLCU85C12H501Z").isEmpty());
    assertFalse(validator.validateValue(Customer.class, "taxCode", "SHORT").isEmpty());
    assertFalse(validator.validateValue(Customer.class, "taxCode", null).isEmpty());
  }

  @Test
  void loanCustomerMustMatchRequestCustomerByIdentityOrPersistedId() {
    Customer owner = new Customer();
    Customer sameId = new Customer();
    Customer other = new Customer();
    LoanRequest request = new LoanRequest();
    Loan loan = new Loan();
    ReflectionTestUtils.setField(request, "customer", owner);
    ReflectionTestUtils.setField(loan, "loanRequest", request);
    ReflectionTestUtils.setField(loan, "customer", owner);
    assertTrue(loan.isCustomerConsistent());
    ReflectionTestUtils.setField(loan, "customer", other);
    assertFalse(loan.isCustomerConsistent());
    ReflectionTestUtils.setField(owner, "customerId", 1L);
    ReflectionTestUtils.setField(sameId, "customerId", 1L);
    ReflectionTestUtils.setField(loan, "customer", sameId);
    assertTrue(loan.isCustomerConsistent());
    ReflectionTestUtils.setField(sameId, "customerId", 2L);
    assertFalse(loan.isCustomerConsistent());
    assertEquals(1, validator.validateProperty(loan, "customerConsistent").size());
    ReflectionTestUtils.setField(loan, "loanRequest", null);
    assertFalse(loan.isCustomerConsistent());
  }
}
