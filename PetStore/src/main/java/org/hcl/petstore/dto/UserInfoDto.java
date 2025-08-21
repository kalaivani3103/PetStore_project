package org.hcl.petstore.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hcl.petstore.validation.ValidationGroups.OnRegister;

public record UserInfoDto(
        @NotBlank(message = "Username is required")
//        @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
        String userName,

        @NotBlank(message = "Password is required")
        @Size(min = 2, message = "Password must be at least 6 characters")
        String password,

        @NotBlank(message = "Roles are required", groups = OnRegister.class)
        String roles) {
}