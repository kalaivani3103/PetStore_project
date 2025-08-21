package org.hcl.petstore.repository;

import org.hcl.petstore.model.Breed;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BreedRepository extends JpaRepository<Breed,Integer> {
    Optional<Breed> findByNameIgnoreCase(String breedName);
}
