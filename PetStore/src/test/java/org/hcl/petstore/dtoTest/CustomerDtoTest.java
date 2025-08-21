package org.hcl.petstore.dtoTest;

import org.hcl.petstore.dto.CustomerDto;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class CustomerDtoTest {

    @Test
    void testCustomerDtoFields() {
        CustomerDto dto = new CustomerDto();
        dto.setId(1);
        dto.setName("Alice");
        dto.setEmail("alice@example.com");
        dto.setPhone(9876543210L);
        dto.setAddress("123 Main St");
        dto.setGender("Female");
        dto.setPassword("secret");
        dto.setDescription("Regular customer");

        assertThat(dto.getId()).isEqualTo(1);
        assertThat(dto.getName()).isEqualTo("Alice");
        assertThat(dto.getEmail()).isEqualTo("alice@example.com");
        assertThat(dto.getPhone()).isEqualTo(9876543210L);
        assertThat(dto.getAddress()).isEqualTo("123 Main St");
        assertThat(dto.getGender()).isEqualTo("Female");
        assertThat(dto.getPassword()).isEqualTo("secret");
        assertThat(dto.getDescription()).isEqualTo("Regular customer");
    }
}