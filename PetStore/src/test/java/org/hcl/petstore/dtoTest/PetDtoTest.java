package org.hcl.petstore.dtoTest;


import org.hcl.petstore.dto.PetDto;
import org.hcl.petstore.model.Breed;
import org.hcl.petstore.model.Category;
import org.hcl.petstore.utiil.PetStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class PetDtoTest {

    @Test
    void testPetDtoFields() {
        Category category = new Category();
        category.setId(1);
        category.setName("Dog");

        Breed breed = new Breed();
        breed.setId(1);
        breed.setName("Labrador");

        PetDto petDto = new PetDto();
        petDto.setId(100);
        petDto.setName("Bruno");
        petDto.setCategory(category);
        petDto.setBreed(breed);
        petDto.setStatus(PetStatus.AVAILABLE);
        petDto.setPhoto("bruno.jpg");
        petDto.setDescription("Friendly dog");

        assertThat(petDto.getId()).isEqualTo(100);
        assertThat(petDto.getName()).isEqualTo("Bruno");
        assertThat(petDto.getCategory().getName()).isEqualTo("Dog");
        assertThat(petDto.getBreed().getName()).isEqualTo("Labrador");
        assertThat(petDto.getStatus()).isEqualTo(PetStatus.AVAILABLE);
        assertThat(petDto.getPhoto()).isEqualTo("bruno.jpg");
        assertThat(petDto.getDescription()).isEqualTo("Friendly dog");
    }
}