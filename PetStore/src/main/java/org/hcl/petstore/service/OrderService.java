package org.hcl.petstore.service;

import jakarta.persistence.criteria.CriteriaBuilder;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hcl.petstore.dao.CustomerDaoService;

import org.hcl.petstore.dao.OrderDaoService;
import org.hcl.petstore.dao.PetDaoService;
import org.hcl.petstore.dto.*;
import org.hcl.petstore.exception.InvalidIdException;
import org.hcl.petstore.mapper.OrderMapper;

import org.hcl.petstore.model.Customer;
import org.hcl.petstore.model.OrderItem;
import org.hcl.petstore.model.Orders;
import org.hcl.petstore.model.Pet;
import org.hcl.petstore.responsestructure.ResponseStructure;
import org.hcl.petstore.utiil.PetStatus;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
@AllArgsConstructor
public class OrderService {
    //    @Autowired
    private final OrderMapper orderMapper;

    //    @Autowired
    private final OrderDaoService orderDao;

    //    @Autowired
    private final PetDaoService petDao;

    //    @Autowired
    private final CustomerDaoService customerDao;

    //    @Autowired
    private final PetService petService;

    //    @Autowired
    private final CustomerService customerService;

    public ResponseEntity<Object> createOrder(OrderRequestDTO order) {
        try {
            Orders orderData = toEntity(order);
            orderData.setPurchasedDate(LocalDate.now());
            for (OrderItem orderitem : orderData.getOrderItems()) {
                orderitem.setOrders(orderData);
                if (orderitem.getPetId() != null) {
                    Optional<Pet> petData = petDao.getByIdAndStatus(orderitem.getPetId());
                    if (petData.isPresent()) {
                        orderitem.setPetName(petData.get().getName());
                        petData.get().setStatus(PetStatus.SOLD);
                    } else {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(ResponseStructure
                                        .builder()
                                        .status(HttpStatus.BAD_REQUEST.value())
                                        .message("Ordered Item is not in Pet table.")
                                        .body(null).build());
                    }
                } else if (orderitem.getPetName() != null) {
                    Optional<Pet> petData = petDao.getByNameAndStatus(orderitem.getPetName());
                    if (petData.isPresent()) {
                        orderitem.setPetId(petData.get().getId());
                        petData.get().setStatus(PetStatus.SOLD);
                    } else {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .body(ResponseStructure
                                        .builder()
                                        .status(HttpStatus.BAD_REQUEST.value())
                                        .message("Ordered Item is not in Pet table.")
                                        .body(null).build());
                    }
                } else {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(ResponseStructure
                                    .builder()
                                    .status(HttpStatus.BAD_REQUEST.value())
                                    .message("Ordered Item is empty. We cannot create order.")
                                    .body(null).build());
                }
            }
            orderData = orderDao.create(orderData);
            OrderDTO orderResult = toDto(orderData);
            List<OrderItemDTO> orderItemData = orderResult.getOrderItems().stream()
                    .peek(item -> item.setOrderId(orderResult.getId()))
                    .toList();
            orderResult.setOrderItems(orderItemData);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(ResponseStructure
                            .builder()
                            .status(HttpStatus.OK.value())
                            .message("Order Created Successfully")
                            .body(orderResult).build());
        } catch (Exception e) {
            throw new InvalidIdException(e.getMessage());
        }
    }

    private Orders toEntity(OrderRequestDTO orderDto) {
        return orderMapper.toEntity(orderDto);
    }

    private OrderDTO toDto(Orders order) {
        return orderMapper.toDto(order);
    }

    public String returnPurchase(int order_id, int customer_id, List<Integer> orderItemID) {
        Orders orders = orderDao.fetchOrder(order_id);
        if (ChronoUnit.DAYS.between(orders.getPurchasedDate(), LocalDate.now()) > 7) {
            throw new InvalidIdException("We regret to inform you that the pet cannot be returned, as the purchase date exceeds the allowable return period.");
        }
        if (orders.getCustomerId() == customer_id) {
            List<OrderItem> orderItems = orderDao.fetchOrderItem(orderItemID);
            if (!orderItems.isEmpty()) {
                for (OrderItem orderItem : orderItems) {
                    orderItem.setReturned(true);
                    orderItem.setReturnedDate(LocalDate.now());
                    OrderItem orderItemData = orderDao.create(orderItem);

                    //update pet status
                    if (orderItem.getPetId() != null) {
                        Optional<Pet> petData = petDao.getById(orderItem.getPetId());
                        if (petData.isPresent()) {
                            petData.get().setStatus(PetStatus.AVAILABLE);
                            petDao.create(petData.get());
                        } else {
                            return "Ordered Item is not in Pet table.";
                        }
                    }
                }
                orders.setStatus("RETURNED");
            } else {
                throw new InvalidIdException("There is no order item active in database.");
            }
        } else {
            throw new InvalidIdException("Ordered Customer id is not equal.");
        }
        return "Successfully returned orders";
    }

    public ResponseEntity<Object> getPurchasedPetList() {
        try {
            List<Customer> customerList = customerDao.getAllCustomers();
            List<CustomerPetListDTO> customerPetList = new ArrayList<>();
            for (Customer customer : customerList) {
                //to convert customer entity into DTO
                CustomerPetListDTO customerPet = customerService.toCustomerPetDTO(customer);

                List<Orders> orders = orderDao.getOrderByCustomer(customer.getId());
                if (orders.isEmpty()) {
                    continue;
                }
                List<Integer> orderIDs = orders.stream()
                        .map(Orders::getId)
                        .collect(Collectors.toList());
                List<OrderItem> orderItemList = orderDao.getOrderItemByNotReturned(orderIDs);

                List<Integer> petIDs = orderItemList.stream()
                        .map(OrderItem::getPetId)
                        .collect(Collectors.toList());
                if (petIDs.isEmpty()) {
                    continue;
                }
                List<Pet> petList = petDao.getAllById(petIDs);

                List<PetDto> pets = new ArrayList<>();
                for (Pet pet : petList) {
                    //to convert pet entity into DTO
                    PetDto petData = petService.toDto(pet);
                    pets.add(petData);
                }
                customerPet.setPets(pets);
                customerPetList.add(customerPet);
            }
            return ResponseEntity.status(HttpStatus.OK).body(ResponseStructure.builder().status(HttpStatus.OK.value()).message("Customer Ordered Pet list").body(customerPetList).build());
        } catch (Exception e) {
            throw new InvalidIdException(e.getMessage());
        }
    }

}
