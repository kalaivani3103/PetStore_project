package org.hcl.petstore.daoTest;

import org.hcl.petstore.dao.CustomerDaoService;
import org.hcl.petstore.model.Customer;
import org.hcl.petstore.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith; // Add this import
import org.mockito.InjectMocks; // Add this import
import org.mockito.Mock;     // Add this import
import org.mockito.junit.jupiter.MockitoExtension; // Add this import

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerDaoServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerDaoService customerDaoService;

    @BeforeEach
    void setUp() {
        // With @ExtendWith(MockitoExtension.class), @Mock and @InjectMocks are handled automatically.
        // No need for manual mock() creation or direct field assignment here.
        // If you were NOT using @ExtendWith, you would need MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreate() {
        Customer customer = new Customer();
        customer.setEmail("test@example.com");
        customer.setName("Test Customer");

        when(customerRepository.save(customer)).thenReturn(customer);

        Customer result = customerDaoService.create(customer);

        assertNotNull(result, "The created customer should not be null");
        assertEquals(customer, result, "The returned customer should be the same as the input");
        verify(customerRepository, times(1)).save(customer); // Verify save was called once
    }

    @Test
    void testCheckCustomer_Found() {
        Customer customer = new Customer();
        customer.setEmail("test@example.com");
        Optional<Customer> expected = Optional.of(customer);

        when(customerRepository.findByEmail("test@example.com")).thenReturn(expected);

        Optional<Customer> result = customerDaoService.checkCustomer(customer);

        assertTrue(result.isPresent(), "Customer should be found");
        assertEquals(expected.get(), result.get(), "Found customer should match the expected one");
        verify(customerRepository, times(1)).findByEmail("test@example.com");
    }

    @Test
    void testCheckCustomer_NotFound() {
        Customer customer = new Customer();
        customer.setEmail("nonexistent@example.com");

        when(customerRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        Optional<Customer> result = customerDaoService.checkCustomer(customer);

        assertFalse(result.isPresent(), "Customer should not be found");
        verify(customerRepository, times(1)).findByEmail("nonexistent@example.com");
    }

    @Test
    void testGetAllCustomers() {
        Customer customer1 = new Customer();
        customer1.setId(1);
        customer1.setName("Alice");
        Customer customer2 = new Customer();
        customer2.setId(2);
        customer2.setName("Bob");

        List<Customer> customerList = Arrays.asList(customer1, customer2);
        when(customerRepository.findAll()).thenReturn(customerList);

        List<Customer> result = customerDaoService.getAllCustomers();

        assertNotNull(result, "The list of customers should not be null");
        assertEquals(2, result.size(), "The list should contain two customers");
        assertEquals(customerList, result, "The returned list should match the expected list");
        verify(customerRepository, times(1)).findAll();
    }

    @Test
    void testGetCustomerById_Found() {
        Integer customerId = 1;
        Customer customer = new Customer();
        customer.setId(customerId);
        customer.setName("Found Customer");

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));

        Optional<Customer> result = customerDaoService.getCustomerById(customerId);

        assertTrue(result.isPresent(), "Customer should be found by ID");
        assertEquals(customer, result.get(), "Found customer should match the expected one");
        verify(customerRepository, times(1)).findById(customerId);
    }

    @Test
    void testGetCustomerById_NotFound() {
        Integer customerId = 99;

        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        Optional<Customer> result = customerDaoService.getCustomerById(customerId);

        assertFalse(result.isPresent(), "Customer should not be found by ID");
        verify(customerRepository, times(1)).findById(customerId);
    }

    @Test
    void testDeleteById() {
        Integer customerId = 1;
        doNothing().when(customerRepository).deleteById(customerId);

        customerDaoService.deleteById(customerId);

        verify(customerRepository, times(1)).deleteById(customerId);
    }

    @Test
    void testGetCustomerByName_Found() {
        String customerName = "John";
        Customer customer = new Customer();
        customer.setName(customerName);

        when(customerRepository.getCustomerByName(customerName)).thenReturn(Optional.of(customer));

        Optional<Customer> result = customerDaoService.getCustomerByName(customerName);

        assertTrue(result.isPresent(), "Customer should be found by name");
        assertEquals(customer, result.get(), "Found customer should match the expected one");
        verify(customerRepository, times(1)).getCustomerByName(customerName);
    }

    @Test
    void testGetCustomerByName_NotFound() {
        String customerName = "NonExistent";

        when(customerRepository.getCustomerByName(customerName)).thenReturn(Optional.empty());

        Optional<Customer> result = customerDaoService.getCustomerByName(customerName);

        assertFalse(result.isPresent(), "Customer should not be found by name");
        verify(customerRepository, times(1)).getCustomerByName(customerName);
    }
}