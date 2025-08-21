package org.hcl.petstore.repository;

import org.hcl.petstore.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem,Integer> {
    @Query("SELECT oi FROM OrderItem oi WHERE oi.orders.id IN :orderIDs AND oi.returned=false")
    public List<OrderItem> findByOrderIdsInAndReturnedFalse(@Param("orderIDs") List<Integer> orderIDs);
}
