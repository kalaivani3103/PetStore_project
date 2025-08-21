package org.hcl.petstore.dtoTest;

import org.hcl.petstore.dto.CustomerPetListDTO;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

public class CustomerPetListDtoTest {

    @Test
    void testCustomerPetListDtoFields() {
        CustomerPetListDTO dto = new CustomerPetListDTO();
        dto.setId(2);
        dto.setName("Bob");
        dto.setEmail("bob@example.com");
        dto.setPhone(1234567890L);
        dto.setAddress("456 Elm St");
        dto.setGender("Male");
        dto.setPets(Collections.emptyList());
        dto.setDescription("Loyal pet owner");

        assertThat(dto.getName()).isEqualTo("Bob");
        assertThat(dto.getPets()).isEmpty();
    }
}
