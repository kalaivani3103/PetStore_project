package org.hcl.petstore.mapperTest;

import org.hcl.petstore.dto.OrderDTO;
import org.hcl.petstore.dto.OrderItemRequestDTO;
import org.hcl.petstore.dto.OrderRequestDTO;
import org.hcl.petstore.mapper.OrderMapper;
import org.hcl.petstore.model.OrderItem;
import org.hcl.petstore.model.Orders;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

class OrderMapperTest {

    private final OrderMapper mapper = Mappers.getMapper(OrderMapper.class);

    @Test
    void testToEntity() {
        OrderItemRequestDTO item1 = new OrderItemRequestDTO();
        item1.setPetId(101);
        item1.setPetName("Tom");

        OrderRequestDTO request = new OrderRequestDTO();
        request.setCustomerId(1);
        request.setNotes("Urgent");
        request.setStatus("ORDERED");
        request.setOrderitem(List.of(item1));

        Orders order = mapper.toEntity(request);

        assertThat(order.getCustomerId()).isEqualTo(1);
        assertThat(order.getNotes()).isEqualTo("Urgent");
        assertThat(order.getStatus()).isEqualTo("ORDERED");
        assertThat(order.getOrderItems()).hasSize(1);
        assertThat(order.getOrderItems().getFirst().getPetId()).isEqualTo(101);
    }

    @Test
    void testToDto() {
        OrderItem item = new OrderItem();
        item.setPetId(101);
        item.setPetName("Tom");

        Orders order = new Orders();
        order.setId(10);
        order.setCustomerId(5);
        order.setNotes("Final");
        order.setStatus("COMPLETED");
        order.setOrderItems(List.of(item));

        OrderDTO dto = mapper.toDto(order);

        assertThat(dto.getId()).isEqualTo(10);
        assertThat(dto.getCustomerId()).isEqualTo(5);
        assertThat(dto.getNotes()).isEqualTo("Final");
        assertThat(dto.getStatus()).isEqualTo("COMPLETED");
        assertThat(dto.getOrderItems()).hasSize(1);
        assertThat(dto.getOrderItems().getFirst().getPetId()).isEqualTo(101);
    }
}