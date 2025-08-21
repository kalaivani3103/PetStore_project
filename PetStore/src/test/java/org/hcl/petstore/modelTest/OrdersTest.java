package org.hcl.petstore.modelTest;

import org.hcl.petstore.model.OrderItem;
import org.hcl.petstore.model.Orders;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class OrdersTest {

    private Orders order;
    private OrderItem item;

    @BeforeEach
    void setUp() {
        item = new OrderItem();
        item.setId(1);
        item.setPetId(100);
        item.setPetName("Tommy");

        order = new Orders();
        order.setId(10);
        order.setPurchasedDate(LocalDate.of(2025, 6, 9));
        order.setCustomerId(501);
        order.setNotes("Urgent delivery");
        order.setStatus("PLACED");
        order.setOrderItems(Collections.singletonList(item));
    }

    @Test
    void testGettersAndSetters() {
        assertEquals(10, order.getId());
        assertEquals(LocalDate.of(2025, 6, 9), order.getPurchasedDate());
        assertEquals(501, order.getCustomerId());
        assertEquals("Urgent delivery", order.getNotes());
        assertEquals("PLACED", order.getStatus());
        assertNotNull(order.getOrderItems());
        assertEquals(1, order.getOrderItems().size());
        assertEquals("Tommy", order.getOrderItems().getFirst().getPetName());
    }

    @Test
    void testAllArgsConstructor() {
        List<OrderItem> items = Collections.singletonList(item);
        Orders fullOrder = new Orders(20, LocalDate.of(2025, 6, 1), 999, "Handle with care", "SHIPPED", items);

        assertEquals(20, fullOrder.getId());
        assertEquals(999, fullOrder.getCustomerId());
        assertEquals("Handle with care", fullOrder.getNotes());
        assertEquals("SHIPPED", fullOrder.getStatus());
        assertEquals(LocalDate.of(2025, 6, 1), fullOrder.getPurchasedDate());
        assertEquals(items, fullOrder.getOrderItems());
    }
}
