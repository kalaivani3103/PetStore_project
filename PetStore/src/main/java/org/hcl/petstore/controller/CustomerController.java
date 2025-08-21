package org.hcl.petstore.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hcl.petstore.dto.CustomerDto;
import org.hcl.petstore.dto.CustomerRequestDTO;
import org.hcl.petstore.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customers")
@Slf4j
@AllArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    public ResponseEntity<Object> create(@Valid @RequestBody CustomerRequestDTO customerRequestJson) {
        return customerService.create(customerRequestJson);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<Object> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getCustomerById(@PathVariable("id") Integer id) {
        return customerService.getCustomerById(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Object> updateCustomerById(@PathVariable("id") Integer id, @RequestBody CustomerDto customerDto) {
        return customerService.updateCustomerById(id, customerDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteCustomerById(@PathVariable("id") Integer id) {
        return customerService.deleteCustomerById(id);
    }
}