package org.hcl.petstore.mapperTest;

import org.hcl.petstore.dto.CustomerDto;
import org.hcl.petstore.dto.CustomerRequestDTO;
import org.hcl.petstore.mapper.CustomerMapper;
import org.hcl.petstore.model.Customer;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.boot.test.context.SpringBootTest; // This import is not used in the final version
import java.util.Collections; // Added import for Collections.emptyList()
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class CustomerMapperTest {

    private final CustomerMapper mapper = Mappers.getMapper(CustomerMapper.class);

    @Test
    void shouldMapCustomerRequestDtoToCustomerEntity() {
        CustomerRequestDTO dto = new CustomerRequestDTO();
        dto.setName("John Doe");
        dto.setEmail("john@example.com");
        dto.setPhone(9876543210L);
        dto.setAddress("123 Main St");
        dto.setGender("Male");
        dto.setPassword("secret");
        dto.setDescription("Test user");

        Customer customer = mapper.toEntity(dto);

        assertThat(customer).isNotNull();
        assertThat(customer.getName()).isEqualTo("John Doe");
        assertThat(customer.getEmail()).isEqualTo("john@example.com");
        assertThat(customer.getPhone()).isEqualTo(9876543210L);
        assertThat(customer.getAddress()).isEqualTo("123 Main St");
        assertThat(customer.getGender()).isEqualTo("Male");
        assertThat(customer.getPassword()).isEqualTo("secret");
        assertThat(customer.getDescription()).isEqualTo("Test user");
        // Verify that ID is null, as it's typically assigned by the database upon creation.
        assertThat(customer.getId()).isNull();
    }

    @Test
    void shouldMapCustomerEntityToCustomerDto() {
        // Given
        Customer customer = new Customer();
        customer.setId(1);
        customer.setName("Jane Doe");
        customer.setEmail("jane@example.com");
        customer.setPhone(1234567890L);
        customer.setAddress("456 Oak Ave");
        customer.setGender("Female");
        customer.setPassword("hashedPassword"); // Assuming password is an internal detail not exposed in DTO
        customer.setDescription("Another test user");

        // When
        CustomerDto dto = mapper.toDto(customer);

        // Then
        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(1);
        assertThat(dto.getName()).isEqualTo("Jane Doe");
        assertThat(dto.getEmail()).isEqualTo("jane@example.com");
        assertThat(dto.getPhone()).isEqualTo(1234567890L);
        assertThat(dto.getAddress()).isEqualTo("456 Oak Ave");
        assertThat(dto.getGender()).isEqualTo("Female");
        assertThat(dto.getDescription()).isEqualTo("Another test user");
    }

    @Test
    void shouldMapListOfCustomerEntitiesToListOfCustomerDtos() {
        // Given
        Customer c1 = new Customer();
        c1.setId(1);
        c1.setName("Alice");
        c1.setEmail("alice@example.com");
        c1.setPhone(111L);
        c1.setAddress("Street 1");
        c1.setGender("Female");
        c1.setDescription("User A");

        Customer c2 = new Customer();
        c2.setId(2);
        c2.setName("Bob");
        c2.setEmail("bob@example.com");
        c2.setPhone(222L);
        c2.setAddress("Street 2");
        c2.setGender("Male");
        c2.setDescription("User B");

        List<Customer> customers = List.of(c1, c2);

        // When
        List<CustomerDto> dtos = mapper.toDtoLists(customers);

        // Then
        assertThat(dtos).isNotNull().hasSize(2);

        assertThat(dtos.get(0).getId()).isEqualTo(1);
        assertThat(dtos.get(0).getName()).isEqualTo("Alice");
        assertThat(dtos.get(0).getEmail()).isEqualTo("alice@example.com");
        assertThat(dtos.get(0).getPhone()).isEqualTo(111L);
        assertThat(dtos.get(0).getAddress()).isEqualTo("Street 1");
        assertThat(dtos.get(0).getGender()).isEqualTo("Female");
        assertThat(dtos.get(0).getDescription()).isEqualTo("User A");

        assertThat(dtos.get(1).getId()).isEqualTo(2);
        assertThat(dtos.get(1).getName()).isEqualTo("Bob");
        assertThat(dtos.get(1).getEmail()).isEqualTo("bob@example.com");
        assertThat(dtos.get(1).getPhone()).isEqualTo(222L);
        assertThat(dtos.get(1).getAddress()).isEqualTo("Street 2");
        assertThat(dtos.get(1).getGender()).isEqualTo("Male");
        assertThat(dtos.get(1).getDescription()).isEqualTo("User B");
    }

    @Test
    void shouldHandleNullCustomerRequestDtoInput() {
        // When
        Customer customer = mapper.toEntity(null);

        // Then
        assertThat(customer).isNull();
    }

    @Test
    void shouldHandleNullCustomerEntityInput() {
        // When
        CustomerDto dto = mapper.toDto(null);

        // Then
        assertThat(dto).isNull();
    }

    @Test
    void shouldHandleEmptyListOfCustomerEntitiesInput() {
        // When
        List<CustomerDto> dtos = mapper.toDtoLists(Collections.emptyList());

        // Then
        assertThat(dtos).isNotNull().isEmpty();
    }

    @Test
    void shouldHandleNullListOfCustomerEntitiesInput() {
        // When
        List<CustomerDto> dtos = mapper.toDtoLists(null);

        // Then
        assertThat(dtos).isNull();
    }
}