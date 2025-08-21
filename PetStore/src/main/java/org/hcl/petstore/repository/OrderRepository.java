package org.hcl.petstore.repository;

import org.hcl.petstore.model.Orders;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Orders,Integer> {
    List<Orders> findByCustomerId(int customerID);

}
