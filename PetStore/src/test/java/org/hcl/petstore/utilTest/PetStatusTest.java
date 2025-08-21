package org.hcl.petstore.utilTest;

import org.hcl.petstore.utiil.PetStatus;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PetStatusTest {

    @Test
    void testEnumValues() {
        PetStatus[] values = PetStatus.values();

        assertThat(values).containsExactly(PetStatus.AVAILABLE, PetStatus.SOLD,PetStatus.PENDING);
    }

    @Test
    void testEnumValueOf() {
        assertThat(PetStatus.valueOf("AVAILABLE")).isEqualTo(PetStatus.AVAILABLE);
        assertThat(PetStatus.valueOf("SOLD")).isEqualTo(PetStatus.SOLD);
    }

    @Test
    void testInvalidEnumValue() {
        assertThrows(IllegalArgumentException.class, () -> {
            PetStatus.valueOf("INVALID");
        });
    }
}