package org.hcl.petstore.controllerTest;

import org.hcl.petstore.controller.OrderController;
import org.hcl.petstore.dto.OrderItemRequestDTO;
import org.hcl.petstore.dto.OrderRequestDTO;
import org.hcl.petstore.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    @InjectMocks
    private OrderController orderController;

    @Mock
    private OrderService orderService;

    private OrderRequestDTO validOrderRequestDTO;
    private OrderRequestDTO emptyOrderItemRequestDTO;
    private OrderRequestDTO noCustomerIdOrderRequestDTO;
    private OrderRequestDTO nullOrderItemRequestDTO;

    private ResponseEntity<Object> serviceSuccessResponse;
    private ResponseEntity<String> returnSuccessResponse;
    private List<Object> purchasedPetList;

    @BeforeEach
    void setUp() {
        OrderItemRequestDTO item1 = new OrderItemRequestDTO(101, "Buddy");
        OrderItemRequestDTO item2 = new OrderItemRequestDTO(102, "Whiskers");

        validOrderRequestDTO = new OrderRequestDTO();
        validOrderRequestDTO.setCustomerId(1);
        validOrderRequestDTO.setNotes("Test order notes");
        validOrderRequestDTO.setStatus("PENDING");
        validOrderRequestDTO.orderitem = Arrays.asList(item1, item2);

        emptyOrderItemRequestDTO = new OrderRequestDTO();
        emptyOrderItemRequestDTO.setCustomerId(2);
        emptyOrderItemRequestDTO.setNotes("Order with no items");
        emptyOrderItemRequestDTO.setStatus("PENDING");
        emptyOrderItemRequestDTO.orderitem = Collections.emptyList();

        noCustomerIdOrderRequestDTO = new OrderRequestDTO();
        noCustomerIdOrderRequestDTO.setCustomerId(0);
        noCustomerIdOrderRequestDTO.setNotes("Order without customer ID");
        noCustomerIdOrderRequestDTO.setStatus("PENDING");
        noCustomerIdOrderRequestDTO.orderitem = Arrays.asList(item1);

        nullOrderItemRequestDTO = new OrderRequestDTO();
        nullOrderItemRequestDTO.setCustomerId(3);
        nullOrderItemRequestDTO.setNotes("Order with null items list");
        nullOrderItemRequestDTO.setStatus("PENDING");
        nullOrderItemRequestDTO.orderitem = null;

        // Mock responses that the orderService methods would return
        serviceSuccessResponse = ResponseEntity.ok("Order created successfully");
        returnSuccessResponse = ResponseEntity.ok("Pets returned successfully");
        purchasedPetList = Collections.singletonList("Pet 1 details"); // This is a List<Object>
    }

    @Test
    void testCreateOrder_Success() {
        when(orderService.createOrder(any(OrderRequestDTO.class))).thenReturn(serviceSuccessResponse);

        ResponseEntity<Object> response = orderController.createOrder(validOrderRequestDTO);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Order created successfully", response.getBody());
    }

    @Test
    void testCreateOrder_ServiceReturnsBadRequest() {
        ResponseEntity<Object> errorResponse = ResponseEntity.badRequest().body("Invalid order data");
        when(orderService.createOrder(any(OrderRequestDTO.class))).thenReturn(errorResponse);

        ResponseEntity<Object> response = orderController.createOrder(validOrderRequestDTO);

        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid order data", response.getBody());
    }

    @Test
    void testCreateOrder_ServiceReturnsInternalServerError() {
        ResponseEntity<Object> errorResponse = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Database error during order creation.");
        when(orderService.createOrder(any(OrderRequestDTO.class))).thenReturn(errorResponse);

        ResponseEntity<Object> response = orderController.createOrder(validOrderRequestDTO);

        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Database error during order creation.", response.getBody());
    }

    @Test
    void testCreateOrder_ServiceThrowsException() {
        when(orderService.createOrder(any(OrderRequestDTO.class))).thenThrow(new RuntimeException("Database error during order creation"));

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
            orderController.createOrder(validOrderRequestDTO);
        });

        assertEquals("Database error during order creation", thrown.getMessage());
    }

    @Test
    void testCreateOrder_NullOrderItemList() {
        ResponseEntity<Object> expectedResponse = ResponseEntity.ok("Order created successfully even with null items list");
        when(orderService.createOrder(any(OrderRequestDTO.class))).thenReturn(expectedResponse);

        ResponseEntity<Object> actualResponse = orderController.createOrder(nullOrderItemRequestDTO);

        assertNotNull(actualResponse);
        assertEquals(HttpStatus.OK, actualResponse.getStatusCode());
        assertEquals("Order created successfully even with null items list", actualResponse.getBody());
    }

    @Test
    void testCreateOrder_EmptyOrderItemList() {
        ResponseEntity<Object> expectedResponse = ResponseEntity.ok("Order created successfully with no items");
        when(orderService.createOrder(any(OrderRequestDTO.class))).thenReturn(expectedResponse);

        ResponseEntity<Object> actualResponse = orderController.createOrder(emptyOrderItemRequestDTO);

        assertNotNull(actualResponse);
        assertEquals(HttpStatus.OK, actualResponse.getStatusCode());
        assertEquals("Order created successfully with no items", actualResponse.getBody());
    }

    @Test
    void testCreateOrder_NoCustomerId() {
        ResponseEntity<Object> expectedErrorResponse = ResponseEntity.badRequest().body("Customer ID is required.");
        when(orderService.createOrder(any(OrderRequestDTO.class))).thenReturn(expectedErrorResponse);

        ResponseEntity<Object> actualResponse = orderController.createOrder(noCustomerIdOrderRequestDTO);

        assertNotNull(actualResponse);
        assertEquals(HttpStatus.BAD_REQUEST, actualResponse.getStatusCode());
        assertEquals("Customer ID is required.", actualResponse.getBody());
    }

    @Test
    void testReturnPet_Success() {
        when(orderService.returnPurchase(anyInt(), anyInt(), anyList())).thenReturn("Pets returned successfully");

        ResponseEntity<String> response = orderController.returnPet(1, 1, Arrays.asList(101, 102));

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Pets returned successfully", response.getBody());
    }

    @Test
    void testReturnPet_ServiceReturnsErrorMessage() {
        when(orderService.returnPurchase(anyInt(), anyInt(), anyList())).thenReturn("Error: Invalid order ID");

        ResponseEntity<String> response = orderController.returnPet(99, 1, Arrays.asList(101));

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Error: Invalid order ID", response.getBody());
    }

    @Test
    void testReturnPet_ServiceThrowsException() {
        when(orderService.returnPurchase(anyInt(), anyInt(), anyList())).thenThrow(new RuntimeException("Transaction failed"));

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
            orderController.returnPet(1, 1, Arrays.asList(101));
        });

        assertEquals("Transaction failed", thrown.getMessage());
    }

    @Test
    void testGetPurchasedPet_Success() {
        ResponseEntity<Object> mockResponse = ResponseEntity.ok(purchasedPetList);
        when(orderService.getPurchasedPetList()).thenReturn(mockResponse);

        ResponseEntity<Object> response = orderController.getPurchasedPet();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(purchasedPetList, response.getBody()); // Assert that the body matches the list
    }

    @Test
    void testGetPurchasedPet_EmptyList() {
        ResponseEntity<Object> mockResponse = ResponseEntity.ok(Collections.emptyList());
        when(orderService.getPurchasedPetList()).thenReturn(mockResponse);

        ResponseEntity<Object> response = orderController.getPurchasedPet();

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Collections.emptyList(), response.getBody()); // Assert that the body is an empty list
    }

    @Test
    void testGetPurchasedPet_ServiceThrowsException() {
        when(orderService.getPurchasedPetList()).thenThrow(new RuntimeException("Error fetching list"));

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
            orderController.getPurchasedPet();
        });

        assertEquals("Error fetching list", thrown.getMessage());
    }
}