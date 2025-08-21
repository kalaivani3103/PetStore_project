package org.hcl.petstore.repository;

import org.hcl.petstore.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer,Integer> {
    Optional<Customer> getCustomerByName(String name);
    Optional<Customer> findByEmail(String email);
}
