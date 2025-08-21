package org.hcl.petstore.mapper;

import org.hcl.petstore.dto.CustomerDto;
import org.hcl.petstore.dto.CustomerPetListDTO;
import org.hcl.petstore.dto.CustomerRequestDTO;
import org.hcl.petstore.model.Customer;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CustomerMapper {
    Customer toEntity(CustomerRequestDTO customerRequest);

    CustomerDto toDto(Customer customer);

    CustomerPetListDTO toCustomerPetDto(Customer customer);

    List<CustomerDto> toDtoLists(List<Customer> allCustomers);
}
