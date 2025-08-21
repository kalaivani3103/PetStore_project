package org.hcl.petstore.dtoTest;

import org.hcl.petstore.dto.PetRequestDTO;
import org.hcl.petstore.model.Breed;
import org.hcl.petstore.model.Category;
import org.hcl.petstore.utiil.PetStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class PetRequestDTOTest {

    @Test
    void testPetRequestDTOFields() {
        Category category = new Category();
        category.setId(1);
        category.setName("Cat");

        Breed breed = new Breed();
        breed.setId(2);
        breed.setName("Siamese");

        PetRequestDTO dto = new PetRequestDTO();
        dto.setName("Whiskers");
        dto.setCategory(category);
        dto.setBreed(breed);
        dto.setStatus(PetStatus.AVAILABLE);
        dto.setPhoto("cat.jpg");
        dto.setDescription("Gentle and calm");

        assertThat(dto.getName()).isEqualTo("Whiskers");
        assertThat(dto.getCategory().getName()).isEqualTo("Cat");
        assertThat(dto.getBreed().getName()).isEqualTo("Siamese");
        assertThat(dto.getStatus()).isEqualTo(PetStatus.AVAILABLE);
        assertThat(dto.getPhoto()).isEqualTo("cat.jpg");
        assertThat(dto.getDescription()).isEqualTo("Gentle and calm");
    }
}