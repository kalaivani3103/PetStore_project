package org.hcl.petstore.modelTest;


import org.hcl.petstore.model.Breed;
import org.hcl.petstore.model.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class BreedTest {

    private Breed breed;
    private Category category;

    @BeforeEach
    void setUp() {
        category = new Category();
        category.setId(1);
        category.setName("Dog");

        breed = new Breed();
        breed.setId(10);
        breed.setName("Labrador");
        breed.setCategory(category);
    }

    @Test
    void testGettersAndSetters() {
        assertEquals(10, breed.getId());
        assertEquals("Labrador", breed.getName());
        assertNotNull(breed.getCategory());
        assertEquals("Dog", breed.getCategory().getName());
    }

    @Test
    void testAllArgsConstructor() {
        Breed newBreed = new Breed(20, "Beagle", category);
        assertEquals(20, newBreed.getId());
        assertEquals("Beagle", newBreed.getName());
        assertEquals(category, newBreed.getCategory());
    }
}
