package org.hcl.petstore.serviceTest;

import org.hcl.petstore.dao.PetDaoService;
import org.hcl.petstore.dto.PetDto;
import org.hcl.petstore.dto.PetRequestDTO;

import org.hcl.petstore.exception.InvalidIdException;
import org.hcl.petstore.mapper.PetMapper;

import org.hcl.petstore.model.Breed;
import org.hcl.petstore.model.Category;
import org.hcl.petstore.model.Pet;
import org.hcl.petstore.responsestructure.ResponseStructure;
import org.hcl.petstore.service.PetService;
import org.hcl.petstore.utiil.PetStatus;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class PetServiceTest {

    @InjectMocks
    private PetService petService;

    @Mock
    private PetDaoService petDao;

    @Mock
    private PetMapper petMapper;

    private Category catCategory;
    private Breed siameseBreed;
    private PetRequestDTO requestDto;
    private Pet entity;
    private PetDto dto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        catCategory = new Category(1, "Cat");
        siameseBreed = new Breed(1, "Siamese", catCategory);

        requestDto = new PetRequestDTO();
        requestDto.setName("Whiskers");
        requestDto.setCategory(catCategory);
        requestDto.setBreed(siameseBreed);
        requestDto.setStatus(PetStatus.AVAILABLE);
        requestDto.setPhoto("whiskers.jpg");
        requestDto.setDescription("Gentle cat");

        entity = new Pet();
        entity.setName("Whiskers");
        entity.setCategory(catCategory);
        entity.setBreed(siameseBreed);
        entity.setStatus(PetStatus.AVAILABLE);

        dto = new PetDto(1, "Whiskers", catCategory, siameseBreed, PetStatus.AVAILABLE, "whiskers.jpg", "Gentle cat");
    }

    @Test
    void create_NewPet_ShouldReturnCreated() {
        when(petDao.checkCategory("Cat")).thenReturn(catCategory);
        when(petDao.checkBreed("Siamese", catCategory)).thenReturn(siameseBreed);

        when(petDao.checkPet(entity)).thenReturn(Optional.empty());

        when(petDao.create(entity)).thenReturn(entity);
        when(petMapper.toEntity(requestDto)).thenReturn(entity);
        when(petMapper.toDto(entity)).thenReturn(dto);

        ResponseEntity<?> resp = petService.create(requestDto);
        assertThat(resp.getStatusCodeValue()).isEqualTo(200);
        verify(petDao).create(entity);
        Assertions.assertNotNull(resp.getBody());
        assertThat(((ResponseStructure<?>)resp.getBody()).getBody()).isEqualTo(dto);
    }

    @Test
    void create_ExistingPet_ShouldUpdateAndReturn() {
        when(petDao.checkCategory("Cat")).thenReturn(catCategory);
        when(petDao.checkBreed("Siamese", catCategory)).thenReturn(siameseBreed);
        when(petMapper.toEntity(requestDto)).thenReturn(entity);

        Pet existing = new Pet();
        existing.setName("OldName");
        when(petDao.checkPet(entity)).thenReturn(Optional.of(existing));

        when(petDao.create(existing)).thenReturn(existing);
        when(petMapper.toDto(existing)).thenReturn(dto);

        ResponseEntity<?> resp = petService.create(requestDto);
        assertThat(resp.getStatusCodeValue()).isEqualTo(200);
        verify(petDao).create(existing);
    }

    @Test
    void getById_ValidId_ShouldReturnPet() {
        Pet found = new Pet(); found.setId(5);
        when(petDao.getById(5)).thenReturn(Optional.of(found));

        ResponseEntity<?> resp = petService.getById(5);
        assertThat(resp.getStatusCodeValue()).isEqualTo(200);
        verify(petDao).getById(5);
    }

    @Test
    void getById_InvalidId_ShouldThrow() {
        when(petDao.getById(99)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> petService.getById(99))
                .isInstanceOf(InvalidIdException.class)
                .hasMessageContaining("Invalid Id To Fetch The Pet.");
    }

    @Test
    void getAll_ShouldReturnList_WithStatus() {
        // Given
        Pet p1 = new Pet(); p1.setId(1); p1.setStatus(PetStatus.AVAILABLE); p1.setName("Pet1");
        Pet p2 = new Pet(); p2.setId(2); p2.setStatus(PetStatus.AVAILABLE); p2.setName("Pet2");
        List<Pet> petsFromDao = List.of(p1, p2);

        PetDto dto1 = new PetDto(1, "Pet1", null, null, PetStatus.AVAILABLE, null, null);
        PetDto dto2 = new PetDto(2, "Pet2", null, null, PetStatus.AVAILABLE, null, null);
        List<PetDto> dtoList = List.of(dto1, dto2);

        when(petDao.getAllByStatus(PetStatus.AVAILABLE.toString())).thenReturn(petsFromDao);
        when(petMapper.toDtoLists(petsFromDao)).thenReturn(dtoList);

        // Act
        ResponseEntity<Object> resp = petService.getAll(PetStatus.AVAILABLE.toString());

        // Then
        assertThat(resp.getStatusCodeValue()).isEqualTo(HttpStatus.OK.value());
        assertThat(resp.getBody()).isInstanceOf(ResponseStructure.class);
        Assertions.assertNotNull(resp.getBody());
        @SuppressWarnings("unchecked")
        List<PetDto> bodies = (List<PetDto>) ((ResponseStructure<?>)resp.getBody()).getBody();
        assertThat(bodies.size()).hasSameClassAs(2);
        assertThat(bodies).isEqualTo(dtoList); // Assert the content
        verify(petDao).getAllByStatus(PetStatus.AVAILABLE.toString()); // Verify findByStatus was called
        verify(petDao, never()).getAll(); // Verify getAll was NOT called
    }


    @Test
    void updateById_Valid_ShouldReturnUpdated() {
        Pet existing = new Pet(); existing.setId(7);
        PetDto updateDto = new PetDto(7, "NewName", catCategory, siameseBreed, PetStatus.SOLD, null, null);

        when(petDao.getById(7)).thenReturn(Optional.of(existing));
        when(petDao.checkCategory("Cat")).thenReturn(catCategory);
        when(petDao.checkBreed("Siamese", catCategory)).thenReturn(siameseBreed);
        when(petDao.create(any(Pet.class))).thenReturn(existing);
        when(petMapper.toDto(existing)).thenReturn(updateDto);

        ResponseEntity<?> resp = petService.updateById(7, updateDto);
        assertThat(resp.getStatusCodeValue()).isEqualTo(200);
        Assertions.assertNotNull(resp.getBody());
        assertThat(((ResponseStructure<?>)resp.getBody()).getBody()).isEqualTo(updateDto);
    }

    @Test
    void updateById_InvalidId_ShouldThrow() {
        when(petDao.getById(8)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> petService.updateById(8, dto))
                .isInstanceOf(InvalidIdException.class);
    }

    @Test
    void deleteById_Valid_ShouldReturnDeleted() {
        Pet toDelete = new Pet(); toDelete.setId(3);
        when(petDao.getById(3)).thenReturn(Optional.of(toDelete));
        doNothing().when(petDao).deleteById(3);
        when(petMapper.toDto(toDelete)).thenReturn(dto);

        ResponseEntity<?> resp = petService.deleteById(3);
        assertThat(resp.getStatusCodeValue()).isEqualTo(200);
        verify(petDao).deleteById(3);
    }

    // —— uploadPetPhoto() ——
    @Test
    void uploadPetPhoto_Valid_ShouldReturnOk() throws IOException {
        MultipartFile file = mock(MultipartFile.class);
        Pet pet = new Pet(); pet.setId(9);
        when(petDao.getById(9)).thenReturn(Optional.of(pet));
        when(file.getOriginalFilename()).thenReturn("photo.jpg");
        doNothing().when(file).transferTo(any(File.class));
        when(petDao.create(pet)).thenReturn(pet);
        when(petMapper.toDto(pet)).thenReturn(dto);

        ResponseEntity<?> resp = petService.uploadPetPhoto(file, 9);
        assertThat(resp.getStatusCodeValue()).isEqualTo(200);
    }

    @Test
    void uploadPetPhoto_InvalidId_ShouldThrow() {
        MultipartFile file = mock(MultipartFile.class);
        when(petDao.getById(10)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> petService.uploadPetPhoto(file, 10))
                .isInstanceOf(InvalidIdException.class);
    }
}
