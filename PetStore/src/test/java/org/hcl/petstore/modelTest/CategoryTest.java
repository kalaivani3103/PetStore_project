package org.hcl.petstore.modelTest;


import org.hcl.petstore.model.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;



import static org.junit.jupiter.api.Assertions.assertEquals;

class CategoryTest {

    private Category category;

    @BeforeEach
    void setUp() {
        category = new Category();
        category.setId(1);
        category.setName("Dog");
    }

    @Test
    void testDefaultConstructorAndSetters() {
        assertEquals(1, category.getId());
        assertEquals("Dog", category.getName());
    }

    @Test
    void testAllArgsConstructor() {
        Category cat = new Category(2, "Cat");
        assertEquals(2, cat.getId());
        assertEquals("Cat", cat.getName());
    }

    @Test
    void testEqualsAndHashCode() {
        Category cat1 = new Category(3, "Bird");
        Category cat2 = new Category(3, "Bird");

        assertEquals(cat1, cat2);
        assertEquals(cat1.hashCode(), cat2.hashCode());
    }

    @Test
    void testToString() {
        String expected = "Category(id=1, name=Dog)";
        assertEquals(expected, category.toString());
    }
}
