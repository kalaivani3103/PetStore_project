package org.hcl.petstore.mapper;

import org.hcl.petstore.dto.PetDto;
import org.hcl.petstore.dto.PetRequestDTO;
import org.hcl.petstore.model.Pet;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PetMapper {

    PetDto toDto(Pet pet);

    Pet toEntity(PetRequestDTO petRequestJson);

    List<PetDto> toDtoLists(List<Pet> pet);
}
