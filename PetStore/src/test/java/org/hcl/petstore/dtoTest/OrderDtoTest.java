package org.hcl.petstore.dtoTest;

import org.hcl.petstore.dto.OrderDTO;
import org.hcl.petstore.dto.OrderItemDTO;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Date; // Keep java.util.Date for OrderItemDTO if it's still used there

import static org.assertj.core.api.Assertions.assertThat;

public class OrderDtoTest {

    @Test
    void testOrderDtoFields() {
        // Assuming OrderItemDTO still uses java.util.Date for returnedDate
        OrderItemDTO item = new OrderItemDTO(10, 1, 100, "Buddy", false, new Date());

        // Correct way to instantiate LocalDate
        OrderDTO dto = new OrderDTO(3, LocalDate.now(), 1, "Handle with care", "ORDERED", Collections.singletonList(item));

        assertThat(dto.getId()).isEqualTo(3);
        assertThat(dto.getPurchasedDate()).isNotNull(); // Check if it's not null, as we set it to LocalDate.now()
        assertThat(dto.getCustomerId()).isEqualTo(1);
        assertThat(dto.getNotes()).isEqualTo("Handle with care");
        assertThat(dto.getStatus()).isEqualTo("ORDERED"); // Added assertion for status
        assertThat(dto.getOrderItems()).hasSize(1);
        assertThat(dto.getOrderItems().getFirst().getPetId()).isEqualTo(100);
    }
}