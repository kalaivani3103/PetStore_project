package org.hcl.petstore.repository;

import org.hcl.petstore.model.Pet;
import org.hcl.petstore.utiil.PetStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PetRepository extends JpaRepository<Pet,Integer> {
    List<Pet> findByBreed_Name(String breedName);

    Optional<Pet> findByName(String name);

    Optional<Pet> findByIdAndStatus(Integer id, PetStatus petStatus);

    Optional<Pet> findByNameAndStatus(String petName, PetStatus petStatus);

    List<Pet> findAllByStatus(PetStatus petStatus);
}
