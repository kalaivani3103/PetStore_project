package org.hcl.petstore.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomerPetListDTO {
    private Integer id;

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Email(message = "Email should be valid")
    @NotBlank(message = "Email is required")
    private String email;

    @NotNull(message = "Phone number is required")
    @Digits(integer = 10, fraction = 0, message = "Phone number must be 10 digits")
    private Long phone;

    @NotBlank(message = "Address is required")
    private String address;

    @Pattern(regexp = "(?i)Male|Female|Other", message = "Gender must be Male, Female, or Other")

    private String gender;

    @NotNull(message = "Pets list cannot be null")
    @Size(min = 1, message = "At least one pet must be provided")
    private List<@Valid PetDto> pets;

    @Size(max = 500, message = "Description must be less than 500 characters")
    private String description;
}
