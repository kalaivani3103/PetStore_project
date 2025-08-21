package org.hcl.petstore.service;

import lombok.AllArgsConstructor;
import org.hcl.petstore.dao.PetDaoService;
import org.hcl.petstore.dto.PetDto;
import org.hcl.petstore.dto.PetRequestDTO;
import org.hcl.petstore.exception.InvalidIdException;
import org.hcl.petstore.mapper.PetMapper;
import org.hcl.petstore.model.Breed;
import org.hcl.petstore.model.Category;
import org.hcl.petstore.model.Pet;
import org.hcl.petstore.responsestructure.ResponseStructure;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class PetService {

    //    @Autowired
    private final PetDaoService petDao;

    //    @Autowired
    private final PetMapper petMapper;


    public ResponseEntity<Object> create(PetRequestDTO petRequestJson) {
        Pet pet = toEntity(petRequestJson);
        Category category = petDao.checkCategory(petRequestJson.getCategory().getName());
        Breed breed = petDao.checkBreed(petRequestJson.getBreed().getName(), category);

        Optional<Pet> petData = petDao.checkPet(pet);
        if (petData.isPresent()) {
            Pet updatePet = petData.get();
            updatePet.setName(pet.getName() != null ? pet.getName() : updatePet.getName());
            updatePet.setDescription(pet.getDescription() != null ? pet.getDescription() : updatePet.getDescription());
            updatePet.setStatus(pet.getStatus() != null ? pet.getStatus() : updatePet.getStatus());
            updatePet.setCategory(category);
            updatePet.setBreed(breed);
            updatePet.setPhoto(pet.getPhoto() != null ? pet.getPhoto() : updatePet.getPhoto());
            Pet savePet = petDao.create(updatePet);
            PetDto result = toDto(savePet);
            return ResponseEntity.status(HttpStatus.OK).body(ResponseStructure.builder().status(HttpStatus.OK.value()).message("Pet Already Exist. We will update pet SuccessFully").body(result).build());
        } else {
            pet.setBreed(breed);
            pet.setCategory(category);
            Pet savePet = petDao.create(pet);
            PetDto result = toDto(savePet);
            return ResponseEntity.status(HttpStatus.OK).body(ResponseStructure.builder().status(HttpStatus.OK.value()).message("Pet Created SuccessFully").body(result).build());
        }
    }


    public PetDto toDto(Pet pet) {
        return petMapper.toDto(pet);
    }

    public Pet toEntity(PetRequestDTO petRequestJson) {
        return petMapper.toEntity(petRequestJson);
    }

    public List<PetDto> toDtoLists(List<Pet> pet) {
        return petMapper.toDtoLists(pet);
    }

    public ResponseEntity<Object> getById(Integer id) {
        Optional<Pet> petById = petDao.getById(id);

        if (petById.isEmpty()) {
            throw InvalidIdException.builder().message("Invalid Id To Fetch The Pet.").build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(ResponseStructure.builder().status(HttpStatus.OK.value()).message("Pet Fetched By Id SuccessFully").body(petById.get()).build());
    }

    public ResponseEntity<Object> getAll(String petStatus) {
        List<Pet> petsList = new ArrayList<>();
        if (petStatus != null) {
            petsList = petDao.getAllByStatus(petStatus);
        } else {
            petsList = petDao.getAll();
        }
        List<PetDto> allPetsDto = toDtoLists(petsList);
        return ResponseEntity.status(HttpStatus.OK).body(ResponseStructure.builder().status(HttpStatus.OK.value()).message("All Pets Fetched Successfully").body(allPetsDto).build());
    }

    public ResponseEntity<Object> updateById(Integer id, PetDto petDto) {
        Optional<Pet> pets = petDao.getById(id);

        if (pets.isEmpty()) {
            throw InvalidIdException.builder().message("Invalid Pet Id").build();
        }
        Pet existingPet = getExistingPet(petDto, pets.get());

        Pet updatedPet = petDao.create(existingPet);

        PetDto updatedPetDto = toDto(updatedPet);

        return ResponseEntity.status(HttpStatus.OK).body(ResponseStructure.builder().status(HttpStatus.OK.value()).message("Pet Updated By Id SuccessFully").body(updatedPetDto).build());
    }

    private Pet getExistingPet(PetDto petDto, Pet existingPet) {
        existingPet.setName(petDto.getName() != null ? petDto.getName() : existingPet.getName());
        existingPet.setDescription(petDto.getDescription() != null ? petDto.getDescription() : existingPet.getDescription());
        existingPet.setStatus(petDto.getStatus() != null ? petDto.getStatus() : existingPet.getStatus());
        existingPet.setCategory(petDto.getCategory() != null ? petDao.checkCategory(petDto.getCategory().getName()) : existingPet.getCategory());
        existingPet.setBreed(petDto.getBreed() != null ? petDao.checkBreed(petDto.getBreed().getName(), existingPet.getCategory()) : existingPet.getBreed());
        existingPet.setPhoto(petDto.getPhoto() != null ? petDto.getPhoto() : existingPet.getPhoto());
        return existingPet;
    }

    public ResponseEntity<Object> deleteById(Integer id) {
        Optional<Pet> pets = petDao.getById(id);
        PetDto petData = null;
        if (pets.isPresent()) {
            Pet pet = pets.get();
            petData = toDto(pet);
            if (petData == null) {
                throw InvalidIdException.builder().message("Invalid Pet ID to Delete" + id).build();
            }
        } else {
            throw InvalidIdException.builder().message("Invalid Pet ID to Delete" + id).build();
        }
        petDao.deleteById(id);
        return ResponseEntity.status(HttpStatus.OK).body(ResponseStructure.builder().status(HttpStatus.OK.value()).message("Pet Fetched By Id SuccessFully").body(petData).build());
    }

    public ResponseEntity<Object> uploadPetPhoto(MultipartFile file, int pid) {
        try {
            Optional<Pet> optionalPet = petDao.getById(pid);
            if (optionalPet.isEmpty()) {
                throw InvalidIdException.builder().message("Invalid Customer Id").build();
            }

            Pet pet = optionalPet.get();
//            String folder_path = "C:\\Users\\karamala.tharun\\OneDrive - HCL TECHNOLOGIES LIMITED\\Pictures";
            String fileName = file.getOriginalFilename();
//            String filePath = folder_path + fileName;

            File file1 = new File(fileName);
            try {
                file.transferTo(file1);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            pet.setPhoto(fileName);
            Pet savePet = petDao.create(pet);

            return ResponseEntity.status(HttpStatus.OK).body(ResponseStructure.builder().status(HttpStatus.OK.value()).message("Photo Added to Customer Successfully").body(savePet).build());
        } catch (InvalidIdException e) {
            throw InvalidIdException.builder().message("Invalid Customer Id").build();
        } catch (Exception e) {
            throw new InvalidIdException(e.getMessage());
        }
    }


}
