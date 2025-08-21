package org.hcl.petstore.modelTest;

import org.hcl.petstore.model.Breed;
import org.hcl.petstore.model.Category;
import org.hcl.petstore.model.Customer;
import org.hcl.petstore.model.Pet;
import org.hcl.petstore.utiil.PetStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PetTest {
    @Test
    void testPetConstructorAndGetters(){
        Category category = new Category(1,"Dog");
        Breed breed = new Breed(1,"Labrador",category);
        Customer customer = new Customer();
        Pet pet = new Pet(1, "Buddy", category, breed, PetStatus.AVAILABLE, "buddy.jpg", "Friendly and active");

        assertEquals(1, pet.getId());
        assertEquals("Buddy", pet.getName());
        assertEquals(category, pet.getCategory());
        assertEquals(breed, pet.getBreed());
        assertEquals(PetStatus.AVAILABLE, pet.getStatus());
        assertEquals("buddy.jpg", pet.getPhoto());
        assertEquals("Friendly and active", pet.getDescription());
    }
    @Test
    void testDefaultConstructorAndSetters() {
        Pet pet = new Pet();
        Category category = new Category(2, "Cat");
        Breed breed = new Breed(2, "Persian",category);
        Customer customer = new Customer();
        pet.setId(2);
        pet.setName("Whiskers");
        pet.setCategory(category);
        pet.setBreed(breed);
        pet.setStatus(PetStatus.SOLD);
        pet.setPhoto("whiskers.jpg");
        pet.setDescription("Calm and cute");
        assertEquals(2, pet.getId());
        assertEquals("Whiskers", pet.getName());
        assertEquals(category, pet.getCategory());
        assertEquals(breed, pet.getBreed());
        assertEquals(PetStatus.SOLD, pet.getStatus());
        assertEquals("whiskers.jpg", pet.getPhoto());
        assertEquals("Calm and cute", pet.getDescription());

}
}
