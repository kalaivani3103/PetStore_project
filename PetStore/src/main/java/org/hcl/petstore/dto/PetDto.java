package org.hcl.petstore.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hcl.petstore.model.Breed;
import org.hcl.petstore.model.Category;
import org.hcl.petstore.utiil.PetStatus;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PetDto {
    private Integer id;

    @NotBlank(message = "Pet name is required")
    @Size(max = 100, message = "Pet name must be less than 100 characters")
    private String name;

    @NotNull(message = "Category is required")
    private Category category;

    @NotNull(message = "Breed is required")
    private Breed breed;

    @NotNull(message = "Status is required")
    private PetStatus status;

    //    @Size(max = 255, message = "Photo URL must be less than 255 characters")
    private String photo;

    @Size(max = 500, message = "Description must be less than 500 characters")
    private String description;
}
