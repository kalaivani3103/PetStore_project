package org.hcl.petstore.dtoTest;

import org.hcl.petstore.dto.OrderItemRequestDTO;
import org.hcl.petstore.dto.OrderRequestDTO;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class OrderRequestDTOTest {

    @Test
    void testOrderRequestDTOFields() {
        OrderItemRequestDTO item1 = new OrderItemRequestDTO();
        item1.petId = 301;
        item1.petName = "Tiger";

        OrderRequestDTO request = new OrderRequestDTO();
        request.setCustomerId(10);
        request.setNotes("Fast delivery");
        request.setStatus("ORDERED");
        request.setOrderitem(List.of(item1));

        assertThat(request.getCustomerId()).isEqualTo(10);
        assertThat(request.getNotes()).isEqualTo("Fast delivery");
        assertThat(request.getStatus()).isEqualTo("ORDERED");
        assertThat(request.getOrderitem()).hasSize(1);
        assertThat(request.getOrderitem().getFirst().petId.equals(301));
        assertThat(request.getOrderitem().getFirst().petName).isEqualTo("Tiger");
    }
}
