package org.hcl.petstore.dtoTest;

import org.hcl.petstore.dto.CustomerRequestDTO;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class CustomerRequestDtoTest {

    @Test
    void testCustomerRequestDtoFields() {
        CustomerRequestDTO dto = new CustomerRequestDTO("Charlie", "charlie@example.com", 1122334455L, "789 Pine St", "Non-binary", "mypassword", "VIP");

        assertThat(dto.getName()).isEqualTo("Charlie");
        assertThat(dto.getEmail()).isEqualTo("charlie@example.com");
        assertThat(dto.getPhone()).isEqualTo(1122334455L);
    }
}