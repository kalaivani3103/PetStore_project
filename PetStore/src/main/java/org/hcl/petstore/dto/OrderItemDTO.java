package org.hcl.petstore.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemDTO {
    private int id;

    @Min(value = 1, message = "Order ID must be a positive number")
    private int orderId;

    @Min(value = 1, message = "Pet ID must be a positive number")
    private int petId;

    @NotBlank(message = "Pet name is required")
    @Size(max = 100, message = "Pet name must be less than 100 characters")
    private String petName;

    private boolean returned;

    @PastOrPresent(message = "Returned date cannot be in the future")
    private Date returnedDate;
}
