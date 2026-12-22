package dev.francescovicidomini.npl_backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.francescovicidomini.npl_backend.models.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

}
