package org.hcl.petstore.service;

import jakarta.persistence.criteria.CriteriaBuilder;
import lombok.AllArgsConstructor;
import org.hcl.petstore.dao.CustomerDaoService;
import org.hcl.petstore.dao.PetDaoService;
import org.hcl.petstore.dto.CustomerDto;
import org.hcl.petstore.dto.CustomerPetListDTO;
import org.hcl.petstore.dto.CustomerRequestDTO;
import org.hcl.petstore.dto.UserInfoDto;
import org.hcl.petstore.exception.InvalidIdException;
import org.hcl.petstore.mapper.CustomerMapper;
import org.hcl.petstore.model.Customer;
import org.hcl.petstore.model.Pet;
import org.hcl.petstore.responsestructure.ResponseStructure;
import org.hcl.petstore.utiil.PetStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class CustomerService {

    private final PetDaoService petDao;

    private final CustomerDaoService customerDao;

    private final CustomerMapper customerMapper;

    private final UserInfoService userInfoService;

    public ResponseEntity<Object> create(CustomerRequestDTO customerRequest)  {
        try {
            Customer customer = toEntity(customerRequest);
            Optional<Customer> customerData = customerDao.checkCustomer(customer);
            if (customerData.isPresent()) {
                Customer updateCustomer = customerData.get();
                updateCustomer.setName(customer.getName() != null ? customer.getName() : updateCustomer.getName());
                updateCustomer.setEmail(customer.getEmail() != null ? customer.getEmail() : updateCustomer.getEmail());
                updateCustomer.setAddress(customer.getAddress() != null ? customer.getAddress() : updateCustomer.getAddress());
                updateCustomer.setPassword(customer.getPassword() != null ? customer.getPassword() : updateCustomer.getPassword());
                updateCustomer.setPhone(customer.getPhone() != null ? customer.getPhone() : updateCustomer.getPhone());
                updateCustomer.setGender(customer.getGender() != null ? customer.getGender() : updateCustomer.getGender());
                updateCustomer.setDescription(customer.getDescription() != null ? customer.getDescription() : updateCustomer.getDescription());

                customer = customerDao.create(updateCustomer);
                CustomerDto result = toDto(customer);
                return ResponseEntity.status(HttpStatus.OK).body(ResponseStructure.builder().status(HttpStatus.OK.value()).message("That Customer already Exist. We successfully update customer Data").body(result).build());
            } else {
                customer = customerDao.create(customer);
                UserInfoDto userInfo = new UserInfoDto(customer.getName(), customer.getPassword(), "ROLE_CUSTOMER");
                userInfoService.createuser(userInfo);
                CustomerDto result = toDto(customer);
                return ResponseEntity.status(HttpStatus.OK).body(ResponseStructure.builder().status(HttpStatus.OK.value()).message("Customer Created Successfully").body(result).build());
            }
        } catch (Exception e) {
            throw new InvalidIdException(e.getMessage());
        }
    }

    public CustomerDto toDto(Customer customer) {
        return customerMapper.toDto(customer);
    }

    public CustomerPetListDTO toCustomerPetDTO(Customer customer) {
        return customerMapper.toCustomerPetDto(customer);
    }

    private Customer toEntity(CustomerRequestDTO customerDto) {
        return customerMapper.toEntity(customerDto);
    }


    public ResponseEntity<Object> getAllCustomers() {
        List<Customer> allCustomers = customerDao.getAllCustomers();
        List<CustomerDto> allCustomersDto = toDtoLists(allCustomers);
        return ResponseEntity.status(HttpStatus.OK).body(ResponseStructure.builder().status(HttpStatus.OK.value()).message("All Customers Fetched Successfully").body(allCustomersDto).build());
    }

    private List<CustomerDto> toDtoLists(List<Customer> allCustomers) {
        return customerMapper.toDtoLists(allCustomers);
    }

    public ResponseEntity<Object> getCustomerById(Integer id) {
        Optional<Customer> optionalCustomer = customerDao.getCustomerById(id);

        if (optionalCustomer.isEmpty()) {
            throw InvalidIdException.builder().message("Invalid Id to Fetch Customer").build();
        }


        Customer customer = optionalCustomer.get();

        CustomerDto customerDto = toDto(customer);


        return ResponseEntity.status(HttpStatus.OK).body(ResponseStructure.builder().status(HttpStatus.OK.value()).message("Customer Fetched By Id Successfully").body(customerDto).build());
    }

    public ResponseEntity<Object> updateCustomerById(Integer id, CustomerDto customerDto) {
        try {
            Optional<Customer> optionalCustomer = customerDao.getCustomerById(id);

            if (optionalCustomer.isEmpty()) {
                throw InvalidIdException.builder().message("Invalid Id to Fetch").build();
            }

            Customer existingCustomer = optionalCustomer.get();

            existingCustomer.setName(customerDto.getName() != null ? customerDto.getName() : existingCustomer.getName());
            existingCustomer.setEmail(customerDto.getEmail() != null ? customerDto.getEmail() : existingCustomer.getEmail());
            existingCustomer.setAddress(customerDto.getAddress() != null ? customerDto.getAddress() : existingCustomer.getAddress());
            existingCustomer.setPassword(customerDto.getPassword() != null ? customerDto.getPassword() : existingCustomer.getPassword());
            existingCustomer.setPhone(customerDto.getPhone() != null ? customerDto.getPhone() : existingCustomer.getPhone());
            existingCustomer.setGender(customerDto.getGender() != null ? customerDto.getGender() : existingCustomer.getGender());
            existingCustomer.setDescription(customerDto.getDescription() != null ? customerDto.getDescription() : existingCustomer.getDescription());

            Customer updateCustomer = customerDao.create(existingCustomer);

            CustomerDto updatedCustomerDto = toDto(updateCustomer);

            return ResponseEntity.status(HttpStatus.OK).body(ResponseStructure.builder().status(HttpStatus.OK.value()).message("Customer Updated By Id Successfully").body(updatedCustomerDto).build());
        } catch (InvalidIdException e) {
            throw InvalidIdException.builder().message("Invalid Id to Fetch").build();
        }
        catch (Exception e) {
            throw new InvalidIdException(e.getMessage());
        }
    }

    public ResponseEntity<Object> deleteCustomerById(Integer id) {
        Optional<Customer> optionalCustomer = customerDao.getCustomerById(id);

        if (optionalCustomer.isEmpty()) {
            throw InvalidIdException.builder().message("Invalid Customer ID to Delete").build();
        }

        Customer customer = optionalCustomer.get();

        CustomerDto customerDto = toDto(customer);


        customerDao.deleteById(id);

        return ResponseEntity.status(HttpStatus.OK).body(ResponseStructure.builder().status(HttpStatus.OK.value()).message("Customer Deleted Successfully For Given Id").body(customerDto).build());
    }

    public ResponseEntity<Object> addPetToCustomer(Integer cid, Integer pid) {
        Optional<Pet> optionalPet = petDao.getById(pid);

        if (optionalPet.isEmpty()) {
            throw InvalidIdException.builder().message("Invalid Pet Id").build();
        }

        Optional<Customer> optionalCustomer = customerDao.getCustomerById(cid);

        if (optionalCustomer.isEmpty()) {
            throw InvalidIdException.builder().message("Invalid Customer Id").build();
        }

        Pet pet = optionalPet.get();

        Customer customer = optionalCustomer.get();

        pet.setStatus(PetStatus.SOLD);

        petDao.create(pet);

        return ResponseEntity.status(HttpStatus.OK).body(ResponseStructure.builder().status(HttpStatus.OK.value()).message("Pet Added to Customer Successfully").body(pet).build());
    }

    public ResponseEntity<Object> uploadCustomerPhoto(MultipartFile file, int cid) {
        Optional<Customer> optionalCustomer = customerDao.getCustomerById(cid);
        if (optionalCustomer.isEmpty()) {
            throw InvalidIdException.builder().message("Invalid Customer Id").build();
        }

        Customer customer = optionalCustomer.get();
        String folder_path = "C:\\Users\\karamala.tharun\\OneDrive - HCL TECHNOLOGIES LIMITED\\Pictures";
        String fileName = file.getOriginalFilename();
        String filePath = folder_path + fileName;

        File file1 = new File(filePath);
        try {
            file.transferTo(file1);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Customer saveCustomer = customerDao.create(customer);
        return ResponseEntity.status(HttpStatus.OK).body(ResponseStructure.builder().status(HttpStatus.OK.value()).message("Photo Added to Customer Successfully").body(saveCustomer).build());
    }

    public ResponseEntity<Object> getCustomerByName(String name) {
        Optional<Customer> optionalCustomer = customerDao.getCustomerByName(name);

        if (optionalCustomer.isEmpty()) {
            throw new RuntimeException("Invalid Customer Name");
        }
        Customer customer = optionalCustomer.get();

        CustomerDto customerDto = toDto(customer);

        return ResponseEntity.status(HttpStatus.OK).body(ResponseStructure.builder().status(HttpStatus.OK.value()).message("Customer Fetched By Name Successfully").body(customerDto).build());
    }

}
