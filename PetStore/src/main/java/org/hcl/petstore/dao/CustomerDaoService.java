package org.hcl.petstore.dao;

import lombok.AllArgsConstructor;
import org.hcl.petstore.model.Customer;
import org.hcl.petstore.repository.CustomerRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@AllArgsConstructor
public class CustomerDaoService {

    //    @Autowired
    public CustomerRepository customerRepository;

    public Customer create(Customer customer) {
        return customerRepository.save(customer);
    }

    public Optional<Customer> checkCustomer(Customer customer) {
        return customerRepository.findByEmail(customer.getEmail());
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Optional<Customer> getCustomerById(Integer id) {
        return customerRepository.findById(id);
    }

    public void deleteById(Integer id) {
        customerRepository.deleteById(id);
    }

    public Optional<Customer> getCustomerByName(String name) {
        return customerRepository.getCustomerByName(name);
    }
}
