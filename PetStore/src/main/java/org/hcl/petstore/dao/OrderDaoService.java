package org.hcl.petstore.dao;


import lombok.AllArgsConstructor;
import org.hcl.petstore.model.OrderItem;
import org.hcl.petstore.model.Orders;
import org.hcl.petstore.repository.OrderItemRepository;
import org.hcl.petstore.repository.OrderRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@AllArgsConstructor
public class OrderDaoService {

//    @Autowired
    private final OrderRepository orderRepo;

//    @Autowired
    private final OrderItemRepository orderItemRepo;

    public Orders create(Orders order) {
        return orderRepo.save(order);
    }

    public OrderItem create(OrderItem orderItem){
        return orderItemRepo.save(orderItem);
    }

    public Orders fetchOrder(int order_id) {
        return orderRepo.findById(order_id)
                .orElseThrow(() -> new RuntimeException("Purchase not found"));
    }

    public List<OrderItem> fetchOrderItem(){
        return orderItemRepo.findAll();
    }
    public List<Orders> fetchOrder(){
        return orderRepo.findAll();
    }

    public List<OrderItem> fetchOrderItem(List<Integer> orderItemIDs){
        return orderItemRepo.findAllById(orderItemIDs);
    }

    public List<OrderItem> getOrderItemByNotReturned(List<Integer> orderIDs){
        return orderItemRepo.findByOrderIdsInAndReturnedFalse(orderIDs);
    }


    public List<Orders> getOrderByCustomer(int customerID){
        return orderRepo.findByCustomerId(customerID);
    }




}
