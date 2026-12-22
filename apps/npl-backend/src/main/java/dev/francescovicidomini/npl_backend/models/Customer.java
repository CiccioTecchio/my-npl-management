package dev.francescovicidomini.npl_backend.models;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name = "customer")
public class Customer {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long customerId;

  @Column(nullable = false, length = 100)
  private String firstName;

  @Column(nullable = false, length = 100)
  private String lastName;

  @Column(nullable = false)
  private LocalDate dateOfBirth;

  @Column(name = "place_of_birth", nullable = false, length = 100)
  private String placeOfBirth;

  @Column(name = "municipality_of_residence", nullable = false, length = 100)
  private String municipalityOfResidence;

  @Column(name = "tax_code", nullable = false, unique = true, length = 16)
  @NotNull
  @Pattern(regexp = "[A-Z0-9]{16}")
  private String taxCode;

  public Customer() {
  }

  public Long getCustomerId() {
    return customerId;
  }

  public String getFirstName() {
    return firstName;
  }

  public String getLastName() {
    return lastName;
  }

  public LocalDate getDateOfBirth() {
    return dateOfBirth;
  }

  public void setDateOfBirth(LocalDate dateOfBirth) {
    this.dateOfBirth = dateOfBirth;
  }

  public String getPlaceOfBirth() {
    return placeOfBirth;
  }

  public String getMunicipalityOfResidence() {
    return municipalityOfResidence;
  }

  public String getTaxCode() {
    return taxCode;
  }
}
