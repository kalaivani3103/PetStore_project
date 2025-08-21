package org.hcl.petstore.dtoTest;

import org.hcl.petstore.dto.OrderItemDTO;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

public class OrderItemDTOTest {

    @Test
    void testOrderItemDTOFields() {
        Date returnDate = new Date();

        OrderItemDTO dto = new OrderItemDTO();
        dto.setId(1);
        dto.setOrderId(101);
        dto.setPetId(202);
        dto.setPetName("Buddy");
        dto.setReturned(true);
        dto.setReturnedDate(returnDate);

        assertThat(dto.getId()).isEqualTo(1);
        assertThat(dto.getOrderId()).isEqualTo(101);
        assertThat(dto.getPetId()).isEqualTo(202);
        assertThat(dto.getPetName()).isEqualTo("Buddy");
        assertThat(dto.isReturned()).isTrue();
        assertThat(dto.getReturnedDate()).isEqualTo(returnDate);
    }
}