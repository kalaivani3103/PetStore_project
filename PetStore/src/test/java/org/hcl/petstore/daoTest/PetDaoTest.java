package org.hcl.petstore.daoTest;

import org.hcl.petstore.dao.PetDaoService;
import org.hcl.petstore.model.Breed;
import org.hcl.petstore.model.Category;
import org.hcl.petstore.model.Pet;
import org.hcl.petstore.repository.BreedRepository;
import org.hcl.petstore.repository.CategoryRepository;
import org.hcl.petstore.repository.PetRepository;
import org.hcl.petstore.utiil.PetStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PetDaoServiceTest {

    @InjectMocks
    private PetDaoService petDaoService;

    @Mock
    private PetRepository petRepository;

    @Mock
    private CategoryRepository categoryRepo;

    @Mock
    private BreedRepository breedRepo;

    private Pet samplePet;
    private Category sampleCategory;
    private Breed sampleBreed;

    @BeforeEach
    void setUp() {
        sampleCategory = new Category();
        sampleCategory.setId(1);
        sampleCategory.setName("Dogs");

        sampleBreed = new Breed();
        sampleBreed.setId(1);
        sampleBreed.setName("Golden Retriever");
        sampleBreed.setCategory(sampleCategory);

        samplePet = new Pet();
        samplePet.setId(1);
        samplePet.setName("Buddy");
        samplePet.setCategory(sampleCategory);
        samplePet.setBreed(sampleBreed);
        samplePet.setStatus(PetStatus.AVAILABLE);
    }

    @Test
    void testCreatePet_Success() {
        when(petRepository.save(any(Pet.class))).thenReturn(samplePet);

        Pet result = petDaoService.create(new Pet());

        assertNotNull(result);
        assertEquals("Buddy", result.getName());
        verify(petRepository, times(1)).save(any(Pet.class));
    }

    @Test
    void testCheckPet_Found() {
        when(petRepository.findByName(anyString())).thenReturn(Optional.of(samplePet));

        Optional<Pet> result = petDaoService.checkPet(samplePet);

        assertTrue(result.isPresent());
        assertEquals("Buddy", result.get().getName());
        verify(petRepository, times(1)).findByName(anyString());
    }

    @Test
    void testCheckPet_NotFound() {
        when(petRepository.findByName(anyString())).thenReturn(Optional.empty());

        Optional<Pet> result = petDaoService.checkPet(samplePet);

        assertFalse(result.isPresent());
        verify(petRepository, times(1)).findByName(anyString());
    }

    @Test
    void testCheckCategory_Exists() {
        when(categoryRepo.findByNameIgnoreCase(anyString())).thenReturn(Optional.of(sampleCategory));

        Category result = petDaoService.checkCategory("Dogs");

        assertNotNull(result);
        assertEquals("Dogs", result.getName());
        verify(categoryRepo, times(1)).findByNameIgnoreCase(anyString());
        verify(categoryRepo, times(0)).save(any(Category.class));
    }

    @Test
    void testCheckCategory_New() {
        when(categoryRepo.findByNameIgnoreCase(anyString())).thenReturn(Optional.empty());
        when(categoryRepo.save(any(Category.class))).thenReturn(sampleCategory);

        Category result = petDaoService.checkCategory("Dogs");

        assertNotNull(result);
        assertEquals("Dogs", result.getName());
        verify(categoryRepo, times(1)).findByNameIgnoreCase(anyString());
        verify(categoryRepo, times(1)).save(any(Category.class));
    }

    @Test
    void testCheckBreed_Exists() {
        when(breedRepo.findByNameIgnoreCase(anyString())).thenReturn(Optional.of(sampleBreed));

        Breed result = petDaoService.checkBreed("Golden Retriever", sampleCategory);

        assertNotNull(result);
        assertEquals("Golden Retriever", result.getName());
        verify(breedRepo, times(1)).findByNameIgnoreCase(anyString());
        verify(breedRepo, times(0)).save(any(Breed.class));
    }

    @Test
    void testCheckBreed_New() {
        when(breedRepo.findByNameIgnoreCase(anyString())).thenReturn(Optional.empty());
        when(breedRepo.save(any(Breed.class))).thenReturn(sampleBreed);

        Breed result = petDaoService.checkBreed("Golden Retriever", sampleCategory);

        assertNotNull(result);
        assertEquals("Golden Retriever", result.getName());
        verify(breedRepo, times(1)).findByNameIgnoreCase(anyString());
        verify(breedRepo, times(1)).save(any(Breed.class));
    }

    @Test
    void testGetById_Found() {
        when(petRepository.findById(anyInt())).thenReturn(Optional.of(samplePet));

        Optional<Pet> result = petDaoService.getById(1);

        assertTrue(result.isPresent());
        assertEquals("Buddy", result.get().getName());
        verify(petRepository, times(1)).findById(anyInt());
    }

    @Test
    void testGetById_NotFound() {
        when(petRepository.findById(anyInt())).thenReturn(Optional.empty());

        Optional<Pet> result = petDaoService.getById(99);

        assertFalse(result.isPresent());
        verify(petRepository, times(1)).findById(anyInt());
    }

    @Test
    void testGetByIdAndStatus_Found() {
        when(petRepository.findByIdAndStatus(anyInt(), any(PetStatus.class))).thenReturn(Optional.of(samplePet));

        Optional<Pet> result = petDaoService.getByIdAndStatus(1);

        assertTrue(result.isPresent());
        assertEquals("Buddy", result.get().getName());
        verify(petRepository, times(1)).findByIdAndStatus(anyInt(), eq(PetStatus.AVAILABLE));
    }

    @Test
    void testGetByIdAndStatus_NotFound() {
        when(petRepository.findByIdAndStatus(anyInt(), any(PetStatus.class))).thenReturn(Optional.empty());

        Optional<Pet> result = petDaoService.getByIdAndStatus(99);

        assertFalse(result.isPresent());
        verify(petRepository, times(1)).findByIdAndStatus(anyInt(), eq(PetStatus.AVAILABLE));
    }

    @Test
    void testGetByNameAndStatus_Found() {
        when(petRepository.findByNameAndStatus(anyString(), any(PetStatus.class))).thenReturn(Optional.of(samplePet));

        Optional<Pet> result = petDaoService.getByNameAndStatus("Buddy");

        assertTrue(result.isPresent());
        assertEquals("Buddy", result.get().getName());
        verify(petRepository, times(1)).findByNameAndStatus(anyString(), eq(PetStatus.AVAILABLE));
    }

    @Test
    void testGetByNameAndStatus_NotFound() {
        when(petRepository.findByNameAndStatus(anyString(), any(PetStatus.class))).thenReturn(Optional.empty());

        Optional<Pet> result = petDaoService.getByNameAndStatus("NonExistent");

        assertFalse(result.isPresent());
        verify(petRepository, times(1)).findByNameAndStatus(anyString(), eq(PetStatus.AVAILABLE));
    }

    @Test
    void testGetAll_Success() {
        List<Pet> pets = Arrays.asList(samplePet, new Pet());
        when(petRepository.findAll()).thenReturn(pets);

        List<Pet> result = petDaoService.getAll();

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(2, result.size());
        verify(petRepository, times(1)).findAll();
    }

    @Test
    void testGetAll_NoPets() {
        when(petRepository.findAll()).thenReturn(Collections.emptyList());

        List<Pet> result = petDaoService.getAll();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(petRepository, times(1)).findAll();
    }

    @Test
    void testGetAllByStatus_Found() {
        List<Pet> pets = Collections.singletonList(samplePet);
        when(petRepository.findAllByStatus(PetStatus.AVAILABLE)).thenReturn(pets);

        List<Pet> result = petDaoService.getAllByStatus("AVAILABLE");

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(PetStatus.AVAILABLE, result.getFirst().getStatus());
        verify(petRepository, times(1)).findAllByStatus(PetStatus.AVAILABLE);
    }

    @Test
    void testGetAllByStatus_NotFound() {
        when(petRepository.findAllByStatus(PetStatus.SOLD)).thenReturn(Collections.emptyList());

        List<Pet> result = petDaoService.getAllByStatus("SOLD");

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(petRepository, times(1)).findAllByStatus(PetStatus.SOLD);
    }

    @Test
    void testDeleteById_Success() {
        doNothing().when(petRepository).deleteById(anyInt());

        petDaoService.deleteById(1);

        verify(petRepository, times(1)).deleteById(anyInt());
    }

    @Test
    void testGetAllById_Found() {
        List<Integer> ids = Arrays.asList(1, 2);
        List<Pet> pets = Arrays.asList(samplePet, new Pet());
        when(petRepository.findAllById(anyIterable())).thenReturn(pets);

        List<Pet> result = petDaoService.getAllById(ids);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(2, result.size());
        verify(petRepository, times(1)).findAllById(ids);
    }

    @Test
    void testGetAllById_NotFound() {
        List<Integer> ids = Arrays.asList(99, 100);
        when(petRepository.findAllById(anyIterable())).thenReturn(Collections.emptyList());

        List<Pet> result = petDaoService.getAllById(ids);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(petRepository, times(1)).findAllById(ids);
    }

    @Test
    void testFindByStatus_Found() {
        List<Pet> pets = Collections.singletonList(samplePet);
        when(petRepository.findAllByStatus(any(PetStatus.class))).thenReturn(pets);

        List<?> result = petDaoService.getAllByStatus(PetStatus.AVAILABLE.toString());

        assertNotNull(result);
        assertTrue(true);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(petRepository, times(1)).findAllByStatus(PetStatus.AVAILABLE);
    }

    @Test
    void testFindByStatus_NotFound() {
        when(petRepository.findAllByStatus(any(PetStatus.class))).thenReturn(Collections.emptyList());

        List<?> result = petDaoService.getAllByStatus(PetStatus.PENDING.toString());

        assertNotNull(result);
        assertTrue(true);
        assertTrue(result.isEmpty());
        verify(petRepository, times(1)).findAllByStatus(PetStatus.PENDING);
    }
}