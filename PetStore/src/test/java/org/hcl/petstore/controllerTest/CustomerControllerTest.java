package org.hcl.petstore.controllerTest;

import org.hcl.petstore.controller.CustomerController;
import org.hcl.petstore.dto.CustomerDto;
import org.hcl.petstore.dto.CustomerRequestDTO;
import org.hcl.petstore.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CustomerControllerTest {

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private CustomerController customerController;

    @BeforeEach
    void setUp() {
        // Remove MockitoAnnotations.openMocks(this); when using @ExtendWith(MockitoExtension.class)
        // @ExtendWith handles the initialization automatically.
    }

    @Test
    void testCreateCustomer_Success() {
        // Given
        CustomerRequestDTO customerRequestDTO = new CustomerRequestDTO();
        customerRequestDTO.setName("John Doe");
        customerRequestDTO.setEmail("john.doe@example.com");
        customerRequestDTO.setPhone(1234567890L);
        customerRequestDTO.setAddress("123 Main St");
        customerRequestDTO.setGender("Male");
        customerRequestDTO.setPassword("password123");


        ResponseEntity<Object> expectedServiceResponse = new ResponseEntity<>("Customer created successfully", HttpStatus.CREATED);

        when(customerService.create(any(CustomerRequestDTO.class))).thenReturn(expectedServiceResponse);

        // When
        ResponseEntity<Object> responseEntity = customerController.create(customerRequestDTO);

        // Then
        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.CREATED, responseEntity.getStatusCode(), "Status code should be CREATED");
        assertEquals("Customer created successfully", responseEntity.getBody(), "Response body should match");
        verify(customerService).create(customerRequestDTO);
    }

    @Test
    void testCreateCustomer_Failure() {
        // Given
        CustomerRequestDTO customerRequestDTO = new CustomerRequestDTO();
        customerRequestDTO.setName("Jane Doe");
        customerRequestDTO.setEmail("jane.doe@example.com");
        customerRequestDTO.setPhone(1234567890L);
        customerRequestDTO.setAddress("456 Oak Ave");
        customerRequestDTO.setGender("Female");
        customerRequestDTO.setPassword("password123");

        ResponseEntity<Object> expectedServiceResponse = new ResponseEntity<>("Failed to create customer: email already exists", HttpStatus.BAD_REQUEST);

        when(customerService.create(any(CustomerRequestDTO.class))).thenReturn(expectedServiceResponse);

        // When
        ResponseEntity<Object> responseEntity = customerController.create(customerRequestDTO);

        // Then
        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode(), "Status code should be BAD_REQUEST");
        assertEquals("Failed to create customer: email already exists", responseEntity.getBody(), "Response body should indicate failure reason");
        verify(customerService).create(customerRequestDTO);
    }

    @Test
    void testGetAllCustomers_Success() {
        // Given
        List<CustomerDto> customerList = Arrays.asList(
                new CustomerDto(1, "Alice", "alice@example.com",9618813117L,"Texas,USA","Male","1802","hello I am Alice"),
                new CustomerDto(2, "Bob", "bob@example.com",987654321L,"NewYork,USA","Female","1234","hey all")
        );
        ResponseEntity<Object> expectedServiceResponse = new ResponseEntity<>(customerList, HttpStatus.OK);

        when(customerService.getAllCustomers()).thenReturn(expectedServiceResponse);

        // When
        ResponseEntity<Object> responseEntity = customerController.getAllCustomers();

        // Then
        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode(), "Status code should be OK");
        assertEquals(customerList, responseEntity.getBody(), "Response body should contain the list of customers");
        verify(customerService).getAllCustomers();
    }

    @Test
    void testGetAllCustomers_EmptyList() {
        // Given
        List<CustomerDto> emptyList = Arrays.asList();
        ResponseEntity<Object> expectedServiceResponse = new ResponseEntity<>(emptyList, HttpStatus.OK);

        when(customerService.getAllCustomers()).thenReturn(expectedServiceResponse);

        // When
        ResponseEntity<Object> responseEntity = customerController.getAllCustomers();

        // Then
        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode(), "Status code should be OK");
        assertEquals(emptyList, responseEntity.getBody(), "Response body should contain an empty list");
        verify(customerService).getAllCustomers();
    }

    @Test
    void testGetCustomerById_Success() {
        // Given
        Integer customerId = 1;
        CustomerDto customerDto = new CustomerDto(customerId, "Bob", "bob@example.com",987654321L,"NewYork,USA","Female","1234","hey all");

        ResponseEntity<Object> expectedServiceResponse = new ResponseEntity<>(customerDto, HttpStatus.OK);

        when(customerService.getCustomerById(customerId)).thenReturn(expectedServiceResponse);

        // When
        ResponseEntity<Object> responseEntity = customerController.getCustomerById(customerId);

        // Then
        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode(), "Status code should be OK");
        assertEquals(customerDto, responseEntity.getBody(), "Response body should contain the customer DTO");
        verify(customerService).getCustomerById(customerId);
    }

    @Test
    void testGetCustomerById_NotFound() {
        // Given
        Integer customerId = 99;
        ResponseEntity<Object> expectedServiceResponse = new ResponseEntity<>("Customer not found", HttpStatus.NOT_FOUND);

        when(customerService.getCustomerById(customerId)).thenReturn(expectedServiceResponse);

        // When
        ResponseEntity<Object> responseEntity = customerController.getCustomerById(customerId);

        // Then
        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.NOT_FOUND, responseEntity.getStatusCode(), "Status code should be NOT_FOUND");
        assertEquals("Customer not found", responseEntity.getBody(), "Response body should indicate customer not found");
        verify(customerService).getCustomerById(customerId);
    }

    @Test
    void testUpdateCustomerById_Success() {
        // Given
        Integer customerId = 1;
        CustomerDto customerDto = new CustomerDto(customerId, "karamala", "karamala.email@example.com",9876543210L,"Texas Australia","Male","0987","hello");
        ResponseEntity<Object> expectedServiceResponse = new ResponseEntity<>("Customer updated successfully", HttpStatus.OK);

        when(customerService.updateCustomerById(eq(customerId), any(CustomerDto.class))).thenReturn(expectedServiceResponse);

        // When
        ResponseEntity<Object> responseEntity = customerController.updateCustomerById(customerId, customerDto);

        // Then
        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode(), "Status code should be OK");
        assertEquals("Customer updated successfully", responseEntity.getBody(), "Response body should confirm successful update");
        verify(customerService).updateCustomerById(customerId, customerDto);
    }

    @Test
    void testUpdateCustomerById_NotFound() {
        // Given
        Integer customerId = 99;
        CustomerDto customerDto = new CustomerDto(customerId, "Non Existent", "non.existent@example.com",1112223333L,"Non Existent Address","Unknown","",""); // Added values to match constructor
        ResponseEntity<Object> expectedServiceResponse = new ResponseEntity<>("Customer not found for update", HttpStatus.NOT_FOUND);

        when(customerService.updateCustomerById(eq(customerId), any(CustomerDto.class))).thenReturn(expectedServiceResponse);

        // When
        ResponseEntity<Object> responseEntity = customerController.updateCustomerById(customerId, customerDto);

        // Then
        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.NOT_FOUND, responseEntity.getStatusCode(), "Status code should be NOT_FOUND");
        assertEquals("Customer not found for update", responseEntity.getBody(), "Response body should indicate customer not found for update");
        verify(customerService).updateCustomerById(customerId, customerDto);
    }

    @Test
    void testDeleteCustomerById_Success() {
        // Given
        Integer customerId = 1;
        ResponseEntity<Object> expectedServiceResponse = new ResponseEntity<>("Customer deleted successfully", HttpStatus.NO_CONTENT);

        when(customerService.deleteCustomerById(customerId)).thenReturn(expectedServiceResponse);

        // When
        ResponseEntity<Object> responseEntity = customerController.deleteCustomerById(customerId);

        // Then
        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.NO_CONTENT, responseEntity.getStatusCode(), "Status code should be NO_CONTENT");
        assertEquals("Customer deleted successfully", responseEntity.getBody(), "Response body should confirm successful deletion");
        verify(customerService).deleteCustomerById(customerId);
    }

    @Test
    void testDeleteCustomerById_NotFound() {
        // Given
        Integer customerId = 99;
        ResponseEntity<Object> expectedServiceResponse = new ResponseEntity<>("Customer not found for deletion", HttpStatus.NOT_FOUND);

        when(customerService.deleteCustomerById(customerId)).thenReturn(expectedServiceResponse);

        // When
        ResponseEntity<Object> responseEntity = customerController.deleteCustomerById(customerId);

        // Then
        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.NOT_FOUND, responseEntity.getStatusCode(), "Status code should be NOT_FOUND");
        assertEquals("Customer not found for deletion", responseEntity.getBody(), "Response body should indicate customer not found for deletion");
        verify(customerService).deleteCustomerById(customerId);
    }
}