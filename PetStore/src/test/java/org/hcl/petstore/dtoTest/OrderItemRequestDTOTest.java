package org.hcl.petstore.dtoTest;

import org.hcl.petstore.dto.OrderItemRequestDTO;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class OrderItemRequestDTOTest {

    @Test
    void testOrderItemRequestDTOFields() {
        OrderItemRequestDTO dto = new OrderItemRequestDTO();
        dto.petId = 200;
        dto.petName = "Shadow";

        assertThat(dto.petId).isEqualTo(200);
        assertThat(dto.petName).isEqualTo("Shadow");
    }
}
