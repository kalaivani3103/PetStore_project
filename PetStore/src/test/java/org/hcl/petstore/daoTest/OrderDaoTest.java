package org.hcl.petstore.daoTest;

import org.hcl.petstore.dao.OrderDaoService;
import org.hcl.petstore.model.OrderItem;
import org.hcl.petstore.model.Orders;
import org.hcl.petstore.repository.OrderItemRepository;
import org.hcl.petstore.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderDaoServiceTest {

    @Mock
    private OrderRepository orderRepo;

    @Mock
    private OrderItemRepository orderItemRepo;


    @InjectMocks
    private OrderDaoService orderDaoService;


    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreateOrder() {
        Orders order = new Orders();
        when(orderRepo.save(order)).thenReturn(order);

        Orders result = orderDaoService.create(order);
        assertEquals(order, result);
    }

    @Test
    void testCreateOrderItem() {
        OrderItem item = new OrderItem();
        when(orderItemRepo.save(item)).thenReturn(item);

        OrderItem result = orderDaoService.create(item);
        assertEquals(item, result);
    }

    @Test
    void testFetchOrderByIdSuccess() {
        Orders order = new Orders();
        when(orderRepo.findById(1)).thenReturn(Optional.of(order));

        Orders result = orderDaoService.fetchOrder(1);
        assertEquals(order, result);
    }

    @Test
    void testFetchOrderByIdNotFound() {
        when(orderRepo.findById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> orderDaoService.fetchOrder(1));
    }

    @Test
    void testFetchAllOrderItems() {
        List<OrderItem> items = List.of(new OrderItem());
        when(orderItemRepo.findAll()).thenReturn(items);

        List<OrderItem> result = orderDaoService.fetchOrderItem();
        assertEquals(items, result);
    }

    @Test
    void testFetchAllOrders() {
        List<Orders> orders = List.of(new Orders());
        when(orderRepo.findAll()).thenReturn(orders);

        List<Orders> result = orderDaoService.fetchOrder();
        assertEquals(orders, result);
    }

    @Test
    void testFetchOrderItemsByIds() {
        List<OrderItem> items = List.of(new OrderItem());
        when(orderItemRepo.findAllById(List.of(1, 2))).thenReturn(items);

        List<OrderItem> result = orderDaoService.fetchOrderItem(List.of(1, 2));
        assertEquals(items, result);
    }

    @Test
    void testGetOrderItemByNotReturned() {
        List<OrderItem> items = List.of(new OrderItem());
        when(orderItemRepo.findByOrderIdsInAndReturnedFalse(List.of(1, 2))).thenReturn(items);

        List<OrderItem> result = orderDaoService.getOrderItemByNotReturned(List.of(1, 2));
        assertEquals(items, result);
    }

    @Test
    void testGetOrderByCustomer() {
        List<Orders> orders = List.of(new Orders());
        when(orderRepo.findByCustomerId(1)).thenReturn(orders);

        List<Orders> result = orderDaoService.getOrderByCustomer(1);
        assertEquals(orders, result);
    }
}
