package org.hcl.petstore.serviceTest;

import org.hcl.petstore.dao.CustomerDaoService;
import org.hcl.petstore.dao.OrderDaoService;
import org.hcl.petstore.dao.PetDaoService;
import org.hcl.petstore.dto.*;
import org.hcl.petstore.mapper.OrderMapper;
import org.hcl.petstore.model.*;
import org.hcl.petstore.responsestructure.ResponseStructure;
import org.hcl.petstore.service.CustomerService;
import org.hcl.petstore.service.OrderService;
import org.hcl.petstore.service.PetService;
import org.hcl.petstore.utiil.PetStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    @Mock
    OrderMapper orderMapper;

    @Mock
    OrderDaoService orderDao;

    @Mock
    PetDaoService petDao;

    @Mock
    CustomerDaoService customerDao;

    @Mock
    PetService petService;

    @Mock
    CustomerService customerService;

    @InjectMocks
    OrderService orderService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }


    @Test
    void createOrder_PetNotFoundById_ReturnsBadRequest() {
        OrderRequestDTO orderRequestDTO = new OrderRequestDTO();
        orderRequestDTO.setCustomerId(1);
        OrderItemRequestDTO itemRequestDTO = new OrderItemRequestDTO();
        itemRequestDTO.setPetId(1);
        orderRequestDTO.setOrderitem(Collections.singletonList(itemRequestDTO));

        Orders orders = new Orders();
        orders.setCustomerId(1);
        OrderItem orderItem = new OrderItem();
        orderItem.setPetId(1);
        orders.setOrderItems(Collections.singletonList(orderItem));

        when(orderMapper.toEntity(any(OrderRequestDTO.class))).thenReturn(orders);
        when(petDao.getByIdAndStatus(anyInt())).thenReturn(Optional.empty());

        ResponseEntity<Object> response = orderService.createOrder(orderRequestDTO);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        ResponseStructure responseStructure = (ResponseStructure) response.getBody();
        assertNotNull(responseStructure);
        assertEquals("Ordered Item is not in Pet table.", responseStructure.getMessage());
        assertNull(responseStructure.getBody());
        verify(petDao, never()).create(any(Pet.class)); // Ensure petDao.create is NOT called
    }

    @Test
    void createOrder_PetNotFoundByName_ReturnsBadRequest() {
        OrderRequestDTO orderRequestDTO = new OrderRequestDTO();
        orderRequestDTO.setCustomerId(1);
        OrderItemRequestDTO itemRequestDTO = new OrderItemRequestDTO();
        itemRequestDTO.setPetName("NonExistentPet");
        orderRequestDTO.setOrderitem(Collections.singletonList(itemRequestDTO));

        Orders orders = new Orders();
        orders.setCustomerId(1);
        OrderItem orderItem = new OrderItem();
        orderItem.setPetName("NonExistentPet");
        orders.setOrderItems(Collections.singletonList(orderItem));

        when(orderMapper.toEntity(any(OrderRequestDTO.class))).thenReturn(orders);
        when(petDao.getByNameAndStatus(anyString())).thenReturn(Optional.empty());

        ResponseEntity<Object> response = orderService.createOrder(orderRequestDTO);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        ResponseStructure responseStructure = (ResponseStructure) response.getBody();
        assertEquals("Ordered Item is not in Pet table.", responseStructure.getMessage());
        assertNull(responseStructure.getBody());
        verify(petDao, never()).create(any(Pet.class)); // Ensure petDao.create is NOT called
    }

    @Test
    void createOrder_EmptyOrderItem_ReturnsBadRequest() {
        OrderRequestDTO orderRequestDTO = new OrderRequestDTO();
        orderRequestDTO.setCustomerId(1);
        OrderItemRequestDTO itemRequestDTO = new OrderItemRequestDTO(); // Both petId and petName are null
        orderRequestDTO.setOrderitem(Collections.singletonList(itemRequestDTO));

        Orders orders = new Orders();
        orders.setCustomerId(1);
        OrderItem orderItem = new OrderItem();
        orders.setOrderItems(Collections.singletonList(orderItem));

        when(orderMapper.toEntity(any(OrderRequestDTO.class))).thenReturn(orders);

        ResponseEntity<Object> response = orderService.createOrder(orderRequestDTO);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        ResponseStructure responseStructure = (ResponseStructure) response.getBody();
        assertEquals("Ordered Item is empty. We cannot create order.", responseStructure.getMessage());
        assertNull(responseStructure.getBody());
        verify(petDao, never()).create(any(Pet.class)); // Ensure petDao.create is NOT called
    }

    @Test
    void returnPurchase_Success() {
        int orderId = 1;
        int customerId = 1;
        List<Integer> orderItemIds = Arrays.asList(101, 102);

        Orders order = new Orders();
        order.setId(orderId);
        order.setCustomerId(customerId);
        order.setPurchasedDate(LocalDate.now().minusDays(5)); // Within 7 days

        OrderItem item1 = new OrderItem();
        item1.setId(101);
        item1.setPetId(1);
        OrderItem item2 = new OrderItem();
        item2.setId(102);
        item2.setPetId(2);
        List<OrderItem> orderItems = Arrays.asList(item1, item2);

        Pet pet1 = new Pet();
        pet1.setId(1);
        pet1.setStatus(PetStatus.SOLD);
        Pet pet2 = new Pet();
        pet2.setId(2);
        pet2.setStatus(PetStatus.SOLD);


        when(orderDao.fetchOrder(orderId)).thenReturn(order);
        when(orderDao.fetchOrderItem(orderItemIds)).thenReturn(orderItems);
        when(petDao.getById(1)).thenReturn(Optional.of(pet1));
        when(petDao.getById(2)).thenReturn(Optional.of(pet2));
        when(orderDao.create(any(OrderItem.class))).thenReturn(item1, item2);
        when(petDao.create(any(Pet.class))).thenReturn(pet1, pet2);

        String result = orderService.returnPurchase(orderId, customerId, orderItemIds);

        assertEquals("Successfully returned orders", result);
        assertTrue(item1.isReturned());
        assertTrue(item2.isReturned());
        assertEquals(PetStatus.AVAILABLE, pet1.getStatus());
        assertEquals(PetStatus.AVAILABLE, pet2.getStatus());
        assertEquals("RETURNED", order.getStatus());
        verify(orderDao, times(1)).fetchOrder(orderId);
        verify(orderDao, times(1)).fetchOrderItem(orderItemIds);
        verify(petDao, times(2)).getById(anyInt());
        verify(orderDao, times(2)).create(any(OrderItem.class));
        verify(petDao, times(2)).create(any(Pet.class));
    }

    @Test
    void returnPurchase_PurchaseDateExceeded_ThrowsRuntimeException() {
        int orderId = 1;
        int customerId = 1;
        List<Integer> orderItemIds = Arrays.asList(101);

        Orders order = new Orders();
        order.setId(orderId);
        order.setCustomerId(customerId);
        order.setPurchasedDate(LocalDate.now().minusDays(8)); // Exceeds 7 days

        when(orderDao.fetchOrder(orderId)).thenReturn(order);

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                orderService.returnPurchase(orderId, customerId, orderItemIds)
        );

        assertEquals("We regret to inform you that the pet cannot be returned, as the purchase date exceeds the allowable return period.", exception.getMessage());
        verify(orderDao, times(1)).fetchOrder(orderId);
        verify(orderDao, never()).fetchOrderItem(anyList());
    }

    @Test
    void returnPurchase_CustomerIdMismatch_ThrowsRuntimeException() {
        int orderId = 1;
        int customerId = 1;
        List<Integer> orderItemIds = Arrays.asList(101);

        Orders order = new Orders();
        order.setId(orderId);
        order.setCustomerId(2); // Mismatch
        order.setPurchasedDate(LocalDate.now().minusDays(5));

        when(orderDao.fetchOrder(orderId)).thenReturn(order);

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                orderService.returnPurchase(orderId, customerId, orderItemIds)
        );

        assertEquals("Ordered Customer id is not equal.", exception.getMessage());
        verify(orderDao, times(1)).fetchOrder(orderId);
        verify(orderDao, never()).fetchOrderItem(anyList());
    }

    @Test
    void returnPurchase_NoActiveOrderItems_ThrowsRuntimeException() {
        int orderId = 1;
        int customerId = 1;
        List<Integer> orderItemIds = Arrays.asList(101);

        Orders order = new Orders();
        order.setId(orderId);
        order.setCustomerId(customerId);
        order.setPurchasedDate(LocalDate.now().minusDays(5));

        when(orderDao.fetchOrder(orderId)).thenReturn(order);
        when(orderDao.fetchOrderItem(orderItemIds)).thenReturn(Collections.emptyList());

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                orderService.returnPurchase(orderId, customerId, orderItemIds)
        );

        assertEquals("There is no order item active in database.", exception.getMessage());
        verify(orderDao, times(1)).fetchOrder(orderId);
        verify(orderDao, times(1)).fetchOrderItem(orderItemIds);
    }

    @Test
    void returnPurchase_PetNotFoundForOrderItem_ReturnsErrorMessage() {
        int orderId = 1;
        int customerId = 1;
        List<Integer> orderItemIds = Arrays.asList(101);

        Orders order = new Orders();
        order.setId(orderId);
        order.setCustomerId(customerId);
        order.setPurchasedDate(LocalDate.now().minusDays(5));

        OrderItem item1 = new OrderItem();
        item1.setId(101);
        item1.setPetId(999); // Non-existent pet
        List<OrderItem> orderItems = Collections.singletonList(item1);

        when(orderDao.fetchOrder(orderId)).thenReturn(order);
        when(orderDao.fetchOrderItem(orderItemIds)).thenReturn(orderItems);
        when(petDao.getById(999)).thenReturn(Optional.empty());
        when(orderDao.create(any(OrderItem.class))).thenReturn(item1); // Mock the orderItem create call

        String result = orderService.returnPurchase(orderId, customerId, orderItemIds);

        assertEquals("Ordered Item is not in Pet table.", result);
        verify(orderDao, times(1)).fetchOrder(orderId);
        verify(orderDao, times(1)).fetchOrderItem(orderItemIds);
        verify(petDao, times(1)).getById(999);
        verify(orderDao, times(1)).create(any(OrderItem.class)); // Order item should still be updated
        verify(petDao, never()).create(any(Pet.class)); // Pet should not be updated
    }

    @Test
    void getPurchasedPetList_Success() {
        Customer customer1 = new Customer();
        customer1.setId(1);
        Customer customer2 = new Customer();
        customer2.setId(2);
        List<Customer> customers = Arrays.asList(customer1, customer2);

        CustomerPetListDTO customerPetDTO1 = new CustomerPetListDTO();
        customerPetDTO1.setId(1);
        CustomerPetListDTO customerPetDTO2 = new CustomerPetListDTO();
        customerPetDTO2.setId(2);

        Orders order1_c1 = new Orders();
        order1_c1.setId(101);
        order1_c1.setCustomerId(1);
        Orders order2_c1 = new Orders();
        order2_c1.setId(102);
        order2_c1.setCustomerId(1);

        OrderItem orderItem1_c1_p1 = new OrderItem();
        orderItem1_c1_p1.setPetId(1);
        OrderItem orderItem2_c1_p2 = new OrderItem();
        orderItem2_c1_p2.setPetId(2);

        Pet pet1 = new Pet();
        pet1.setId(1);
        PetDto petDto1 = new PetDto();
        petDto1.setId(1);
        Pet pet2 = new Pet();
        pet2.setId(2);
        PetDto petDto2 = new PetDto();
        petDto2.setId(2);

        when(customerDao.getAllCustomers()).thenReturn(customers);
        when(customerService.toCustomerPetDTO(customer1)).thenReturn(customerPetDTO1);
        when(customerService.toCustomerPetDTO(customer2)).thenReturn(customerPetDTO2);

        // For customer 1
        when(orderDao.getOrderByCustomer(1)).thenReturn(Arrays.asList(order1_c1, order2_c1));
        when(orderDao.getOrderItemByNotReturned(Arrays.asList(101, 102)))
                .thenReturn(Arrays.asList(orderItem1_c1_p1, orderItem2_c1_p2));
        when(petDao.getAllById(Arrays.asList(1, 2))).thenReturn(Arrays.asList(pet1, pet2));
        when(petService.toDto(pet1)).thenReturn(petDto1);
        when(petService.toDto(pet2)).thenReturn(petDto2);

        // For customer 2 (no orders)
        when(orderDao.getOrderByCustomer(2)).thenReturn(Collections.emptyList());


        ResponseEntity<Object> response = orderService.getPurchasedPetList();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        ResponseStructure responseStructure = (ResponseStructure) response.getBody();
        assertEquals("Customer Ordered Pet list", responseStructure.getMessage());
        List<CustomerPetListDTO> resultList = (List<CustomerPetListDTO>) responseStructure.getBody();
        assertNotNull(resultList);
        assertEquals(1, resultList.size()); // Only customer 1 should be in the list
        assertEquals(1, resultList.get(0).getId());
        assertEquals(2, resultList.get(0).getPets().size());
        assertTrue(resultList.get(0).getPets().stream().anyMatch(p -> p.getId() == 1));
        assertTrue(resultList.get(0).getPets().stream().anyMatch(p -> p.getId() == 2));

        verify(customerDao, times(1)).getAllCustomers();
        verify(customerService, times(2)).toCustomerPetDTO(any(Customer.class));
        verify(orderDao, times(1)).getOrderByCustomer(1);
        verify(orderDao, times(1)).getOrderByCustomer(2);
        verify(orderDao, times(1)).getOrderItemByNotReturned(Arrays.asList(101, 102));
        verify(petDao, times(1)).getAllById(Arrays.asList(1, 2));
        verify(petService, times(2)).toDto(any(Pet.class));
    }

    @Test
    void getPurchasedPetList_NoCustomers() {
        when(customerDao.getAllCustomers()).thenReturn(Collections.emptyList());

        ResponseEntity<Object> response = orderService.getPurchasedPetList();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        ResponseStructure responseStructure = (ResponseStructure) response.getBody();
        assertEquals("Customer Ordered Pet list", responseStructure.getMessage());
        List<CustomerPetListDTO> resultList = (List<CustomerPetListDTO>) responseStructure.getBody();
        assertNotNull(resultList);
        assertTrue(resultList.isEmpty());

        verify(customerDao, times(1)).getAllCustomers();
        verify(customerService, never()).toCustomerPetDTO(any(Customer.class));
        verify(orderDao, never()).getOrderByCustomer(anyInt());
    }

    @Test
    void getPurchasedPetList_CustomersWithNoOrders() {
        Customer customer1 = new Customer();
        customer1.setId(1);
        List<Customer> customers = Collections.singletonList(customer1);

        CustomerPetListDTO customerPetDTO1 = new CustomerPetListDTO();
        customerPetDTO1.setId(1);

        when(customerDao.getAllCustomers()).thenReturn(customers);
        when(customerService.toCustomerPetDTO(customer1)).thenReturn(customerPetDTO1);
        when(orderDao.getOrderByCustomer(1)).thenReturn(Collections.emptyList());

        ResponseEntity<Object> response = orderService.getPurchasedPetList();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        ResponseStructure responseStructure = (ResponseStructure) response.getBody();
        assertEquals("Customer Ordered Pet list", responseStructure.getMessage());
        List<CustomerPetListDTO> resultList = (List<CustomerPetListDTO>) responseStructure.getBody();
        assertNotNull(resultList);
        assertTrue(resultList.isEmpty());

        verify(customerDao, times(1)).getAllCustomers();
        verify(customerService, times(1)).toCustomerPetDTO(customer1);
        verify(orderDao, times(1)).getOrderByCustomer(1);
        verify(orderDao, never()).getOrderItemByNotReturned(anyList());
    }

    @Test
    void getPurchasedPetList_OrdersWithNoOrderItems() {
        Customer customer1 = new Customer();
        customer1.setId(1);
        List<Customer> customers = Collections.singletonList(customer1);

        CustomerPetListDTO customerPetDTO1 = new CustomerPetListDTO();
        customerPetDTO1.setId(1);

        Orders order1_c1 = new Orders();
        order1_c1.setId(101);
        order1_c1.setCustomerId(1);

        when(customerDao.getAllCustomers()).thenReturn(customers);
        when(customerService.toCustomerPetDTO(customer1)).thenReturn(customerPetDTO1);
        when(orderDao.getOrderByCustomer(1)).thenReturn(Collections.singletonList(order1_c1));
        when(orderDao.getOrderItemByNotReturned(Collections.singletonList(101))).thenReturn(Collections.emptyList());

        ResponseEntity<Object> response = orderService.getPurchasedPetList();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        ResponseStructure responseStructure = (ResponseStructure) response.getBody();
        assertEquals("Customer Ordered Pet list", responseStructure.getMessage());
        List<CustomerPetListDTO> resultList = (List<CustomerPetListDTO>) responseStructure.getBody();
        assertNotNull(resultList);
        assertTrue(resultList.isEmpty());

        verify(customerDao, times(1)).getAllCustomers();
        verify(customerService, times(1)).toCustomerPetDTO(customer1);
        verify(orderDao, times(1)).getOrderByCustomer(1);
        verify(orderDao, times(1)).getOrderItemByNotReturned(Collections.singletonList(101));
        verify(petDao, never()).getAllById(anyList());
    }

}