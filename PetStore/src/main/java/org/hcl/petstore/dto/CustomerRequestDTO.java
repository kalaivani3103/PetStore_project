package org.hcl.petstore.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerRequestDTO {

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

    @NotBlank(message = "Password is required")
    @Size(min =2, message = "Password must be at least 6 characters")
    private String password;

    @Size(max = 500, message = "Description must be less than 500 characters")
    private String description;

}
