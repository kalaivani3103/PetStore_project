package org.hcl.petstore.dao;

import lombok.AllArgsConstructor;
import org.hcl.petstore.model.Breed;
import org.hcl.petstore.model.Category;
import org.hcl.petstore.model.Pet;
import org.hcl.petstore.repository.BreedRepository;
import org.hcl.petstore.repository.CategoryRepository;
import org.hcl.petstore.repository.PetRepository;
import org.hcl.petstore.utiil.PetStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@AllArgsConstructor
public class PetDaoService {

//    @Autowired
    private final PetRepository petRepository;

//    @Autowired
    private final CategoryRepository categoryRepo;

//    @Autowired
    private final BreedRepository breedRepo;

    public Pet create(Pet pet) {
        return petRepository.save(pet);
    }

    public Optional<Pet> checkPet(Pet pet) {
        return petRepository.findByName(pet.getName());
    }

    public Category checkCategory(String categoryName) {
        Category category = categoryRepo.findByNameIgnoreCase(categoryName)
                .orElseGet(() -> {
                    Category newCat = new Category();
                    newCat.setName(categoryName);
                    return categoryRepo.save(newCat);
                });
        return category;
    }

    public Breed checkBreed(String breedName, Category category) {
        Breed breed = breedRepo.findByNameIgnoreCase(breedName)
                .orElseGet(() -> {
                    Breed newBreed = new Breed();
                    newBreed.setName(breedName);
                    newBreed.setCategory(category);
                    return breedRepo.save(newBreed);
                });
        return breed;
    }

    public Optional<Pet> getById(Integer id) {
        return petRepository.findById(id);
    }

    public Optional<Pet> getByIdAndStatus(Integer id) {
        return petRepository.findByIdAndStatus(id, PetStatus.AVAILABLE);
    }

    public Optional<Pet> getByNameAndStatus(String petName) {
        return petRepository.findByNameAndStatus(petName, PetStatus.AVAILABLE);
    }

    public List<Pet> getAll() {
        return petRepository.findAll();
    }

    public List<Pet> getAllByStatus(String status) {
        if (status.equalsIgnoreCase(PetStatus.AVAILABLE.toString())) {
            return petRepository.findAllByStatus(PetStatus.AVAILABLE);
        } else if (status.equalsIgnoreCase(PetStatus.SOLD.toString())) {
            return petRepository.findAllByStatus(PetStatus.SOLD);
        } else {
            return petRepository.findAllByStatus(PetStatus.PENDING);
        }
    }


    public void deleteById(Integer id) {
        petRepository.deleteById(id);
    }

    public List<Pet> getAllById(List<Integer> petIds) {
        return petRepository.findAllById(petIds);
    }


}
