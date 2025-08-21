package org.hcl.petstore.controllerTest;

import org.hcl.petstore.controller.PetController;
import org.hcl.petstore.dto.PetDto;
import org.hcl.petstore.dto.PetRequestDTO;
import org.hcl.petstore.model.Category;
import org.hcl.petstore.service.PetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PetControllerTest {

    @Mock
    private PetService petService;

    @InjectMocks
    private PetController petController;

    @BeforeEach
    void setUp() {
    }

    @Test
    void testCreatePet() {
        PetRequestDTO petRequestDTO = new PetRequestDTO();
        petRequestDTO.setName("Buddy");
        petRequestDTO.setCategory(new Category(1,"dog"));
        ResponseEntity<Object> expectedResponse = new ResponseEntity<>("Pet created successfully", HttpStatus.CREATED);

        when(petService.create(any(PetRequestDTO.class))).thenReturn(expectedResponse);

        ResponseEntity<Object> responseEntity = petController.create(petRequestDTO);

        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.CREATED, responseEntity.getStatusCode(), "Status code should be CREATED");
        assertEquals("Pet created successfully", responseEntity.getBody(), "Response body should match");
        verify(petService).create(petRequestDTO);
    }

    @Test
    void testGetPetById_Success() {
        Integer petId = 1;
        PetDto petDto = new PetDto();
        petDto.setId(petId);
        petDto.setName("Max");
        ResponseEntity<Object> expectedResponse = new ResponseEntity<>(petDto, HttpStatus.OK);

        when(petService.getById(petId)).thenReturn(expectedResponse);

        ResponseEntity<Object> responseEntity = petController.getById(petId);

        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode(), "Status code should be OK");
        assertEquals(petDto, responseEntity.getBody(), "Response body should contain the petDto");
        verify(petService).getById(petId);
    }

    @Test
    void testGetPetById_NotFound() {
        Integer petId = 99;
        ResponseEntity<Object> expectedResponse = new ResponseEntity<>("Pet not found", HttpStatus.NOT_FOUND);

        when(petService.getById(petId)).thenReturn(expectedResponse);

        ResponseEntity<Object> responseEntity = petController.getById(petId);

        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.NOT_FOUND, responseEntity.getStatusCode(), "Status code should be NOT_FOUND");
        assertEquals("Pet not found", responseEntity.getBody(), "Response body should indicate pet not found");
        verify(petService).getById(petId);
    }

    @Test
    void testGetAllPets_NoStatus() {
        ResponseEntity<Object> expectedResponse = new ResponseEntity<>("List of all pets", HttpStatus.OK);

        when(petService.getAll(null)).thenReturn(expectedResponse);

        ResponseEntity<Object> responseEntity = petController.getAll(null);

        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode(), "Status code should be OK");
        assertEquals("List of all pets", responseEntity.getBody(), "Response body should contain list of all pets");
        verify(petService).getAll(null);
    }

    @Test
    void testGetAllPets_WithStatus() {
        String petStatus = "available";
        ResponseEntity<Object> expectedResponse = new ResponseEntity<>("List of available pets", HttpStatus.OK);

        when(petService.getAll(petStatus)).thenReturn(expectedResponse);

        ResponseEntity<Object> responseEntity = petController.getAll(petStatus);

        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode(), "Status code should be OK");
        assertEquals("List of available pets", responseEntity.getBody(), "Response body should contain list of available pets");
        verify(petService).getAll(petStatus);
    }

    @Test
    void testUpdatePetById_Success() {
        Integer petId = 1;
        PetDto petDto = new PetDto();
        petDto.setName("Updated Max");
        ResponseEntity<Object> expectedResponse = new ResponseEntity<>("Pet updated successfully", HttpStatus.OK);

        when(petService.updateById(eq(petId), any(PetDto.class))).thenReturn(expectedResponse);

        ResponseEntity<Object> responseEntity = petController.updateById(petId, petDto);

        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode(), "Status code should be OK");
        assertEquals("Pet updated successfully", responseEntity.getBody(), "Response body should confirm successful update");
        verify(petService).updateById(petId, petDto);
    }

    @Test
    void testUpdatePetById_NotFound() {
        Integer petId = 99;
        PetDto petDto = new PetDto();
        petDto.setName("Non Existent Pet");
        ResponseEntity<Object> expectedResponse = new ResponseEntity<>("Pet not found for update", HttpStatus.NOT_FOUND);

        when(petService.updateById(eq(petId), any(PetDto.class))).thenReturn(expectedResponse);

        ResponseEntity<Object> responseEntity = petController.updateById(petId, petDto);

        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.NOT_FOUND, responseEntity.getStatusCode(), "Status code should be NOT_FOUND");
        assertEquals("Pet not found for update", responseEntity.getBody(), "Response body should indicate pet not found");
        verify(petService).updateById(petId, petDto);
    }

    @Test
    void testDeletePetById_Success() {
        Integer petId = 1;
        ResponseEntity<Object> expectedResponse = new ResponseEntity<>("Pet deleted successfully", HttpStatus.NO_CONTENT);

        when(petService.deleteById(petId)).thenReturn(expectedResponse);

        ResponseEntity<Object> responseEntity = petController.deleteById(petId);

        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.NO_CONTENT, responseEntity.getStatusCode(), "Status code should be NO_CONTENT");
        assertEquals("Pet deleted successfully", responseEntity.getBody(), "Response body should confirm successful deletion");
        verify(petService).deleteById(petId);
    }

    @Test
    void testDeletePetById_NotFound() {
        Integer petId = 99;
        ResponseEntity<Object> expectedResponse = new ResponseEntity<>("Pet not found for deletion", HttpStatus.NOT_FOUND);

        when(petService.deleteById(petId)).thenReturn(expectedResponse);

        ResponseEntity<Object> responseEntity = petController.deleteById(petId);

        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.NOT_FOUND, responseEntity.getStatusCode(), "Status code should be NOT_FOUND");
        assertEquals("Pet not found for deletion", responseEntity.getBody(), "Response body should indicate pet not found");
        verify(petService).deleteById(petId);
    }

    @Test
    void testUploadPetPhoto_Success() {
        int petId = 1;
        String fileName = "test-image.jpg";
        byte[] content = "some image data".getBytes();
        MultipartFile mockFile = new MockMultipartFile(fileName, fileName, "image/jpeg", content);

        ResponseEntity<Object> expectedResponse = new ResponseEntity<>("Photo uploaded successfully for pet ID: " + petId, HttpStatus.OK);

        when(petService.uploadPetPhoto(any(MultipartFile.class), eq(petId))).thenReturn(expectedResponse);

        ResponseEntity<Object> responseEntity = petController.uploadPetPhoto(mockFile, petId);

        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode(), "Status code should be OK");
        assertEquals("Photo uploaded successfully for pet ID: " + petId, responseEntity.getBody(), "Response body should confirm photo upload");
        verify(petService).uploadPetPhoto(mockFile, petId);
    }

    @Test
    void testUploadPetPhoto_PetNotFound() {
        int petId = 99;
        String fileName = "test-image.jpg";
        byte[] content = "some image data".getBytes();
        MultipartFile mockFile = new MockMultipartFile(fileName, fileName, "image/jpeg", content);

        ResponseEntity<Object> expectedResponse = new ResponseEntity<>("Pet not found to upload photo", HttpStatus.NOT_FOUND);

        when(petService.uploadPetPhoto(any(MultipartFile.class), eq(petId))).thenReturn(expectedResponse);

        ResponseEntity<Object> responseEntity = petController.uploadPetPhoto(mockFile, petId);

        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.NOT_FOUND, responseEntity.getStatusCode(), "Status code should be NOT_FOUND");
        assertEquals("Pet not found to upload photo", responseEntity.getBody(), "Response body should indicate pet not found for photo upload");
        verify(petService).uploadPetPhoto(mockFile, petId);
    }

    @Test
    void testUploadPetPhoto_EmptyFile() {
        int petId = 1;
        String fileName = "empty-file.jpg";
        byte[] content = new byte[0];
        MultipartFile mockFile = new MockMultipartFile(fileName, fileName, "image/jpeg", content);

        ResponseEntity<Object> expectedResponse = new ResponseEntity<>("File is empty", HttpStatus.BAD_REQUEST);

        when(petService.uploadPetPhoto(any(MultipartFile.class), eq(petId))).thenReturn(expectedResponse);

        ResponseEntity<Object> responseEntity = petController.uploadPetPhoto(mockFile, petId);

        assertNotNull(responseEntity, "Response entity should not be null");
        assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode(), "Status code should be BAD_REQUEST");
        assertEquals("File is empty", responseEntity.getBody(), "Response body should indicate empty file");
        verify(petService).uploadPetPhoto(mockFile, petId);
    }
}