package org.hcl.petstore.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequestDTO {
    @Min(value = 1, message = "Customer ID must be a positive number")
    private int customerId;

    @Size(max = 500, message = "Notes must be less than 500 characters")
    private String notes;

    @NotBlank(message = "Status is required")

    private String status;

    public List<OrderItemRequestDTO> orderitem;
}
