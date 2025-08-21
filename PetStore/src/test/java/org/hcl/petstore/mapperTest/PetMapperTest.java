package org.hcl.petstore.mapperTest;


import org.hcl.petstore.dto.PetDto;
import org.hcl.petstore.dto.PetRequestDTO;

import org.hcl.petstore.mapper.PetMapper;
import org.hcl.petstore.model.Breed;
import org.hcl.petstore.model.Category;
import org.hcl.petstore.model.Customer;
import org.hcl.petstore.model.Pet;
import org.hcl.petstore.utiil.PetStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PetMapperTest {

    private PetMapper petMapper;

    @BeforeEach
    void setUp() {
        petMapper = Mappers.getMapper(PetMapper.class);
    }

    @Test
    void testToDto() {
        Pet pet = new Pet(
                1,
                "Max",
                new Category(1, "Dog"),
                new Breed(1, "Bulldog",new Category(1, "Dog")),
                PetStatus.AVAILABLE,
                "max.jpg",
                "Playful"
        );

        PetDto dto = petMapper.toDto(pet);

        assertThat(dto).isNotNull();
        assertThat(dto.getId()).isEqualTo(1);
        assertThat(dto.getName()).isEqualTo("Max");
        assertThat(dto.getCategory().getName()).isEqualTo("Dog");
        assertThat(dto.getBreed().getName()).isEqualTo("Bulldog");
        assertThat(dto.getStatus()).isEqualTo(PetStatus.AVAILABLE);
        assertThat(dto.getPhoto()).isEqualTo("max.jpg");
        assertThat(dto.getDescription()).isEqualTo("Playful");
    }

    @Test
    void testToEntity() {
        PetRequestDTO request = new PetRequestDTO();
        request.setName("Luna");
        request.setCategory(new Category(1,"Cat"));
        request.setBreed(new Breed(1,"Persian",request.getCategory()));
        request.setStatus(PetStatus.SOLD);
        request.setPhoto("luna.jpg");
        request.setDescription("Soft and calm");

        Pet pet = petMapper.toEntity(request);

        assertThat(pet).isNotNull();
        assertThat(pet.getName()).isEqualTo("Luna");
        assertThat(pet.getStatus()).isEqualTo(PetStatus.SOLD);
        assertThat(pet.getPhoto()).isEqualTo("luna.jpg");
        assertThat(pet.getDescription()).isEqualTo("Soft and calm");
    }

    @Test
    void testToDtoLists() {
        Pet pet1 = new Pet(1, "Max", new Category(1, "Dog"), new Breed(1, "Labrador",new Category(1, "Dog")),
                PetStatus.AVAILABLE, "max.jpg", "Friendly");
        Pet pet2 = new Pet(2, "Luna", new Category(2, "Cat"), new Breed(2, "Persian",new Category(1, "Dog")),
                PetStatus.SOLD, "luna.jpg", "Quiet");

        List<PetDto> dtoList = petMapper.toDtoLists(List.of(pet1, pet2));

        assertThat(dtoList).hasSize(2);
        assertThat(dtoList.get(0).getName()).isEqualTo("Max");
        assertThat(dtoList.get(1).getName()).isEqualTo("Luna");
    }
}
