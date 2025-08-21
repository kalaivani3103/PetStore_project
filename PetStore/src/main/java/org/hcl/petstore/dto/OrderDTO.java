package org.hcl.petstore.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDTO {
    private int id;

    private LocalDate purchasedDate;

    @Min(value = 1, message = "Customer ID must be a positive number")
    private int customerId;

    @Size(max = 500, message = "Notes must be less than 500 characters")
    private String notes;

    @NotBlank(message = "Status is required")
    private String status;

    private List<OrderItemDTO> orderItems;
}
