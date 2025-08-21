package org.hcl.petstore.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hcl.petstore.dto.OrderRequestDTO;
import org.hcl.petstore.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@RequestMapping("/orders")
@AllArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/createOrder")
    public ResponseEntity<Object> createOrder(@Valid @RequestBody OrderRequestDTO orderRequestJson) {
        log.info("orders " + orderRequestJson);
        return orderService.createOrder(orderRequestJson);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PutMapping("/return")
    public ResponseEntity<String> returnPet(@RequestParam("orderId") int orderId, @RequestParam("customerID") int customerId, @RequestParam("orderItemID") List<Integer> orderItemID) {
        return ResponseEntity.ok(orderService.returnPurchase(orderId, customerId, orderItemID));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/orderPetList")
    public ResponseEntity<Object> getPurchasedPet(){
        return orderService.getPurchasedPetList();
    }
}
