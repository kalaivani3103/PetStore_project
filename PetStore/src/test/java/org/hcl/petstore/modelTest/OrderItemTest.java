package org.hcl.petstore.modelTest;

import org.hcl.petstore.model.OrderItem;
import org.hcl.petstore.model.Orders;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class OrderItemTest {

    private OrderItem orderItem;
    private Orders order;

    @BeforeEach
    void setUp() {
        order = new Orders();
        order.setId(101);

        orderItem = new OrderItem();
        orderItem.setId(1);
        orderItem.setOrders(order);
        orderItem.setPetId(55);
        orderItem.setPetName("Luna");
        orderItem.setReturned(true);
        orderItem.setReturnedDate(LocalDate.now());
    }

    @Test
    void testGettersAndSetters() {
        assertEquals(1, orderItem.getId());
        assertEquals(order, orderItem.getOrders());
        assertEquals(55, orderItem.getPetId());
        assertEquals("Luna", orderItem.getPetName());
        assertTrue(orderItem.isReturned());
        assertEquals(LocalDate.now(), orderItem.getReturnedDate());
    }

    @Test
    void testAllArgsConstructor() {
        LocalDate date = LocalDate.of(2025, 6, 1);
        OrderItem item = new OrderItem(2, order, 99, "Max", false, date);

        assertEquals(2, item.getId());
        assertEquals(order, item.getOrders());
        assertEquals(99, item.getPetId());
        assertEquals("Max", item.getPetName());
        assertFalse(item.isReturned());
        assertEquals(date, item.getReturnedDate());
    }
}