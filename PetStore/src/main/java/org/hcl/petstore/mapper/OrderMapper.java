package org.hcl.petstore.mapper;

import org.hcl.petstore.dto.OrderDTO;
import org.hcl.petstore.dto.OrderRequestDTO;
import org.hcl.petstore.model.Orders;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    @Mapping(source="orderitem",target = "orderItems")
    Orders toEntity(OrderRequestDTO orderRequestDTO);

    OrderDTO toDto(Orders order);

}
