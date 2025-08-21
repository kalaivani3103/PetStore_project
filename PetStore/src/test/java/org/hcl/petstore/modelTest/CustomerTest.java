package org.hcl.petstore.modelTest;


import org.hcl.petstore.model.Customer;
import org.hcl.petstore.model.Pet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CustomerTest {

        private Customer customer;

    @BeforeEach
        void setUp() {
            Pet pet1 = new Pet();
            pet1.setId(1);
            pet1.setName("Buddy");

        Pet pet2 = new Pet();
            pet2.setId(2);
            pet2.setName("Whiskers");

            customer = new Customer();
            customer.setId(100);
            customer.setName("John Doe");
            customer.setEmail("john@example.com");
            customer.setPhone(9876543210L);
            customer.setAddress("123 Main Street");
            customer.setGender("Male");
            customer.setPassword("securePass");
            customer.setDescription("Loves pets");

        }

        @Test
        void testCustomerGetters() {
            assertEquals(100, customer.getId());
            assertEquals("John Doe", customer.getName());
            assertEquals("john@example.com", customer.getEmail());
            assertEquals(9876543210L, customer.getPhone());
            assertEquals("123 Main Street", customer.getAddress());
            assertEquals("Male", customer.getGender());
            assertEquals("securePass", customer.getPassword());
            assertEquals("Loves pets", customer.getDescription());

        }

        @Test
        void testAllArgsConstructor() {
            Customer newCustomer = new Customer(
                    200,
                    "Alice Smith",
                    "alice@example.com",
                    9876501234L,
                    "456 Park Avenue",
                    "Female",
                    "alicePass",
                    "Pet lover"
            );

            assertEquals(200, newCustomer.getId());
            assertEquals("Alice Smith", newCustomer.getName());
            assertEquals("alice@example.com", newCustomer.getEmail());
            assertEquals(9876501234L, newCustomer.getPhone());
            assertEquals("456 Park Avenue", newCustomer.getAddress());
            assertEquals("Female", newCustomer.getGender());
            assertEquals("alicePass", newCustomer.getPassword());
            assertEquals("Pet lover", newCustomer.getDescription());

        }
    }

