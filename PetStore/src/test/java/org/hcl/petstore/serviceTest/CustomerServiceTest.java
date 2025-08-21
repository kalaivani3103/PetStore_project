package org.hcl.petstore.serviceTest;

import org.hcl.petstore.dao.CustomerDaoService;
import org.hcl.petstore.dao.PetDaoService;
import org.hcl.petstore.dto.CustomerDto;
import org.hcl.petstore.dto.CustomerRequestDTO;
import org.hcl.petstore.dto.UserInfoDto;
import org.hcl.petstore.exception.InvalidIdException;
import org.hcl.petstore.mapper.CustomerMapper;
import org.hcl.petstore.model.Customer;
import org.hcl.petstore.model.Pet;
import org.hcl.petstore.service.CustomerService;
import org.hcl.petstore.service.UserInfoService;
import org.hcl.petstore.utiil.PetStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class CustomerServiceTest {

    @InjectMocks
    private CustomerService customerService;

    @Mock
    private CustomerDaoService customerDao;

    @Mock
    private PetDaoService petDao;

    @Mock
    private CustomerMapper customerMapper;

    @Mock
    private UserInfoService userInfoService;

    private Customer customer;
    private CustomerDto customerDto;
    private CustomerRequestDTO customerRequestDTO;
    private UserInfoDto userInfoDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        customer = new Customer();
        customer.setId(1);
        customer.setName("John");
        customer.setEmail("john@example.com");
        customer.setAddress("123 Main St");
        customer.setPassword("password");
        customer.setPhone(1234567890L);
        customer.setGender("Male");
        customer.setDescription("Test customer");

        customerDto = new CustomerDto();
        customerDto.setId(1);
        customerDto.setName("John");
        customerDto.setEmail("john@example.com");
        customerDto.setAddress("123 Main St");
        customerDto.setPassword("password");
        customerDto.setPhone(1234567890L);
        customerDto.setGender("Male");
        customerDto.setDescription("Test customer");

        customerRequestDTO = new CustomerRequestDTO();
        customerRequestDTO.setName("John");
        customerRequestDTO.setEmail("john@example.com");
        customerRequestDTO.setAddress("123 Main St");
        customerRequestDTO.setPassword("password");
        customerRequestDTO.setPhone(1234567890L);
        customerRequestDTO.setGender("Male");
        customerRequestDTO.setDescription("Test customer");
        userInfoDto=new UserInfoDto(customer.getName(),customer.getPassword(),"ROLE_CUSTOMER");
    }

    @Test
    void testCreateCustomer_NewCustomer() {
        when(customerMapper.toEntity(customerRequestDTO)).thenReturn(customer);
        when(customerDao.checkCustomer(customer)).thenReturn(Optional.empty());
        when(customerDao.create(customer)).thenReturn(customer);
        when(customerMapper.toDto(customer)).thenReturn(customerDto);
        when(userInfoService.createuser(userInfoDto)).thenReturn(userInfoDto);

        ResponseEntity<Object> response = customerService.create(customerRequestDTO);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(customerDao, times(1)).checkCustomer(customer);
        verify(customerDao, times(1)).create(customer);
        verify(customerMapper, times(1)).toDto(customer);
    }

    @Test
    void testCreateCustomer_UpdateExisting() {
        Customer existingCustomer = new Customer();
        existingCustomer.setId(1);
        existingCustomer.setName("Old Name");
        existingCustomer.setEmail("old@example.com");

        when(customerMapper.toEntity(customerRequestDTO)).thenReturn(customer);
        when(customerDao.checkCustomer(customer)).thenReturn(Optional.of(existingCustomer));
        when(customerDao.create(any(Customer.class))).thenReturn(customer); // Returns the updated customer
        when(customerMapper.toDto(any(Customer.class))).thenReturn(customerDto);

        ResponseEntity<Object> response = customerService.create(customerRequestDTO);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(customerDao, times(1)).checkCustomer(customer);
        verify(customerDao, times(1)).create(any(Customer.class)); // Verify update operation
        verify(customerMapper, times(1)).toDto(any(Customer.class));
    }

    @Test
    void testGetAllCustomers_Success() {
        List<Customer> customers = new ArrayList<>();
        customers.add(customer);
        List<CustomerDto> customerDtos = new ArrayList<>();
        customerDtos.add(customerDto);

        when(customerDao.getAllCustomers()).thenReturn(customers);
        when(customerMapper.toDtoLists(customers)).thenReturn(customerDtos);

        ResponseEntity<Object> response = customerService.getAllCustomers();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(customerDao, times(1)).getAllCustomers();
        verify(customerMapper, times(1)).toDtoLists(customers);
    }

    @Test
    void testGetAllCustomers_NoCustomers() {
        List<Customer> customers = new ArrayList<>();
        when(customerDao.getAllCustomers()).thenReturn(customers);
        when(customerMapper.toDtoLists(customers)).thenReturn(new ArrayList<>());

        ResponseEntity<Object> response = customerService.getAllCustomers();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(customerDao, times(1)).getAllCustomers();
        verify(customerMapper, times(1)).toDtoLists(customers);
    }

    @Test
    void testGetCustomerById_Valid() {
        when(customerDao.getCustomerById(1)).thenReturn(Optional.of(customer));
        when(customerMapper.toDto(customer)).thenReturn(customerDto);

        ResponseEntity<Object> response = customerService.getCustomerById(1);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(customerDao, times(1)).getCustomerById(1);
        verify(customerMapper, times(1)).toDto(customer);
    }

    @Test
    void testGetCustomerById_Invalid() {
        when(customerDao.getCustomerById(1)).thenReturn(Optional.empty());

        InvalidIdException thrown = assertThrows(InvalidIdException.class, () -> customerService.getCustomerById(1));
        assertEquals("Invalid Id to Fetch Customer", thrown.getMessage());
        verify(customerDao, times(1)).getCustomerById(1);
        verifyNoInteractions(customerMapper);
    }

    @Test
    void testUpdateCustomerById_Valid() {
        when(customerDao.getCustomerById(1)).thenReturn(Optional.of(customer));
        when(customerDao.create(any(Customer.class))).thenReturn(customer);
        when(customerMapper.toDto(any(Customer.class))).thenReturn(customerDto);

        ResponseEntity<Object> response = customerService.updateCustomerById(1, customerDto);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(customerDao, times(1)).getCustomerById(1);
        verify(customerDao, times(1)).create(any(Customer.class));
        verify(customerMapper, times(1)).toDto(any(Customer.class));
    }

    @Test
    void testUpdateCustomerById_InvalidId() {
        when(customerDao.getCustomerById(1)).thenReturn(Optional.empty());

        InvalidIdException thrown = assertThrows(InvalidIdException.class, () -> customerService.updateCustomerById(1, customerDto));
        assertEquals("Invalid Id to Fetch", thrown.getMessage());
        verify(customerDao, times(1)).getCustomerById(1);
        verifyNoMoreInteractions(customerDao); // No further DAO calls after id check
        verifyNoInteractions(customerMapper);
    }

    @Test
    void testDeleteCustomerById_Valid() {
        when(customerDao.getCustomerById(1)).thenReturn(Optional.of(customer));
        doNothing().when(customerDao).deleteById(1);
        when(customerMapper.toDto(customer)).thenReturn(customerDto);

        ResponseEntity<Object> response = customerService.deleteCustomerById(1);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(customerDao, times(1)).getCustomerById(1);
        verify(customerDao, times(1)).deleteById(1);
        verify(customerMapper, times(1)).toDto(customer);
    }

    @Test
    void testDeleteCustomerById_InvalidId() {
        when(customerDao.getCustomerById(1)).thenReturn(Optional.empty());

        InvalidIdException thrown = assertThrows(InvalidIdException.class, () -> customerService.deleteCustomerById(1));
        assertEquals("Invalid Customer ID to Delete", thrown.getMessage());
        verify(customerDao, times(1)).getCustomerById(1);
        verifyNoMoreInteractions(customerDao);
        verifyNoInteractions(customerMapper);
    }

    @Test
    void testAddPetToCustomer_Valid() {
        Pet pet = new Pet();
        pet.setId(2);
        pet.setStatus(PetStatus.AVAILABLE);

        when(petDao.getById(2)).thenReturn(Optional.of(pet));
        when(customerDao.getCustomerById(1)).thenReturn(Optional.of(customer));
        when(petDao.create(any(Pet.class))).thenReturn(pet); // Expect create to be called with updated pet

        ResponseEntity<Object> response = customerService.addPetToCustomer(1, 2);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(PetStatus.SOLD, pet.getStatus()); // Verify pet status is updated
        verify(petDao, times(1)).getById(2);
        verify(customerDao, times(1)).getCustomerById(1);
        verify(petDao, times(1)).create(pet);
    }

    @Test
    void testAddPetToCustomer_InvalidPetId() {
        when(petDao.getById(2)).thenReturn(Optional.empty());

        InvalidIdException thrown = assertThrows(InvalidIdException.class, () -> customerService.addPetToCustomer(1, 2));
        assertEquals("Invalid Pet Id", thrown.getMessage());
        verify(petDao, times(1)).getById(2);
        verifyNoInteractions(customerDao); // Customer DAO should not be called if pet is invalid
        verifyNoMoreInteractions(petDao);
    }

    @Test
    void testAddPetToCustomer_InvalidCustomerId() {
        Pet pet = new Pet();
        pet.setId(2);
        pet.setStatus(PetStatus.AVAILABLE);

        when(petDao.getById(2)).thenReturn(Optional.of(pet));
        when(customerDao.getCustomerById(1)).thenReturn(Optional.empty());

        InvalidIdException thrown = assertThrows(InvalidIdException.class, () -> customerService.addPetToCustomer(1, 2));
        assertEquals("Invalid Customer Id", thrown.getMessage());
        verify(petDao, times(1)).getById(2);
        verify(customerDao, times(1)).getCustomerById(1);
        verifyNoMoreInteractions(petDao); // No further pet DAO calls
    }

    @Test
    void testUploadCustomerPhoto_Success() throws IOException {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(customerDao.getCustomerById(1)).thenReturn(Optional.of(customer));
        when(mockFile.getOriginalFilename()).thenReturn("photo.jpg");
        doNothing().when(mockFile).transferTo(any(File.class));
        when(customerDao.create(any(Customer.class))).thenReturn(customer);

        ResponseEntity<Object> response = customerService.uploadCustomerPhoto(mockFile, 1);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(customerDao, times(1)).getCustomerById(1);
        verify(mockFile, times(1)).getOriginalFilename();
        verify(mockFile, times(1)).transferTo(any(File.class));
        verify(customerDao, times(1)).create(any(Customer.class));
    }

    @Test
    void testUploadCustomerPhoto_InvalidCustomerId() {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(customerDao.getCustomerById(1)).thenReturn(Optional.empty());

        InvalidIdException thrown = assertThrows(InvalidIdException.class, () -> customerService.uploadCustomerPhoto(mockFile, 1));
        assertEquals("Invalid Customer Id", thrown.getMessage());
        verify(customerDao, times(1)).getCustomerById(1);
        verifyNoInteractions(mockFile);
        verifyNoMoreInteractions(customerDao);
    }

    @Test
    void testUploadCustomerPhoto_IOException() throws IOException {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(customerDao.getCustomerById(1)).thenReturn(Optional.of(customer));
        when(mockFile.getOriginalFilename()).thenReturn("photo.jpg");
        doThrow(new IOException("Test IO Exception")).when(mockFile).transferTo(any(File.class));

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> customerService.uploadCustomerPhoto(mockFile, 1));
        assertEquals("java.io.IOException: Test IO Exception", thrown.getMessage());
        verify(customerDao, times(1)).getCustomerById(1);
        verify(mockFile, times(1)).getOriginalFilename();
        verify(mockFile, times(1)).transferTo(any(File.class));
        verifyNoMoreInteractions(customerDao); // create should not be called
    }

    @Test
    void testGetCustomerByName_Valid() {
        when(customerDao.getCustomerByName("John")).thenReturn(Optional.of(customer));
        when(customerMapper.toDto(customer)).thenReturn(customerDto);

        ResponseEntity<Object> response = customerService.getCustomerByName("John");
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        verify(customerDao, times(1)).getCustomerByName("John");
        verify(customerMapper, times(1)).toDto(customer);
    }

    @Test
    void testGetCustomerByName_InvalidName() {
        when(customerDao.getCustomerByName(anyString())).thenReturn(Optional.empty());

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> customerService.getCustomerByName("NonExistent"));
        assertEquals("Invalid Customer Name", thrown.getMessage());
        verify(customerDao, times(1)).getCustomerByName("NonExistent");
        verifyNoInteractions(customerMapper);
    }
}