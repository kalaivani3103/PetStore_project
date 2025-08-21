package org.hcl.petstore.exceptionTest;

import org.hcl.petstore.exception.InvalidIdException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InvalidIdExceptionTest {

    @Test
    void testConstructorAndGetter() {
        InvalidIdException exception = new InvalidIdException("Invalid Pet ID");

        assertThat(exception.getMessage()).isEqualTo("Invalid Pet ID");
    }

    @Test
    void testBuilder() {
        InvalidIdException exception = InvalidIdException.builder()
                .message("Invalid Pet ID from builder")
                .build();

        assertThat(exception.getMessage()).isEqualTo("Invalid Pet ID from builder");
    }

    @Test
    void testNoArgsConstructor() {
        InvalidIdException exception = new InvalidIdException();
        exception.setMessage("Message via setter");

        assertThat(exception.getMessage()).isEqualTo("Message via setter");
    }
}