package org.hcl.petstore.exceptionhandlerTest;

import org.hcl.petstore.exception.InvalidIdException;
import org.hcl.petstore.exceptionhandler.PetExceptionHandler;
import org.hcl.petstore.responsestructure.ResponseStructure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetExceptionHandlerTest {

    private PetExceptionHandler petExceptionHandler;

    @BeforeEach
    void setUp() {
        petExceptionHandler = new PetExceptionHandler();
    }

    @Test
    void testInvalidIdException_Success() {
        // Given
        String errorMessage = "Invalid customer ID to fetch";
        InvalidIdException exception = InvalidIdException.builder().message(errorMessage).build();

        // When
        ResponseEntity<?> responseEntity = petExceptionHandler.invalidIdException(exception);

        // Then
        assertNotNull(responseEntity);
        assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());

        // Assert the ResponseStructure content
        Object body = responseEntity.getBody();
        assertNotNull(body);
        assertTrue(body instanceof ResponseStructure);

        ResponseStructure responseStructure = (ResponseStructure) body;
        assertEquals(HttpStatus.BAD_REQUEST.value(), responseStructure.getStatus());
        assertEquals("Not Found", responseStructure.getMessage()); // This message is hardcoded in your handler
        assertEquals(errorMessage, responseStructure.getBody()); // The actual exception message is in the body
    }

//    @Test
//    void testHandleRuntimeException_Success() {
//        // Given
//        String runtimeErrorMessage = "Something went wrong during processing.";
//        RuntimeException exception = new RuntimeException(runtimeErrorMessage);
//
//        // When
//        ResponseEntity<Map<String, Object>> responseEntity = petExceptionHandler.handleRuntimeException(exception);
//
//        // Then
//        assertNotNull(responseEntity);
//        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, responseEntity.getStatusCode());
//
//        // Assert the Map content
//        Map<String, Object> errorBody = responseEntity.getBody();
//        assertNotNull(errorBody);
//        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), errorBody.get("status"));
//        assertEquals(runtimeErrorMessage, errorBody.get("message"));
//    }

    @Test
    void testInvalidIdException_NoMessageProvided() {
        // Given
        InvalidIdException exception = InvalidIdException.builder().build(); // No message provided

        // When
        ResponseEntity<?> responseEntity = petExceptionHandler.invalidIdException(exception);

        // Then
        assertNotNull(responseEntity);
        assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());

        Object body = responseEntity.getBody();
        assertNotNull(body);
        assertTrue(body instanceof ResponseStructure);

        ResponseStructure responseStructure = (ResponseStructure) body;
        assertEquals(HttpStatus.BAD_REQUEST.value(), responseStructure.getStatus());
        assertEquals("Not Found", responseStructure.getMessage());
        assertEquals(null, responseStructure.getBody()); // Ensure body is null if no message was set in exception
    }

//    @Test
//    void testHandleRuntimeException_NullMessage() {
//        // Given
//        RuntimeException exception = new RuntimeException(); // RuntimeException with no message
//
//        // When
//        ResponseEntity<Map<String, Object>> responseEntity = petExceptionHandler.handleRuntimeException(exception);
//
//        // Then
//        assertNotNull(responseEntity);
//        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, responseEntity.getStatusCode());
//
//        Map<String, Object> errorBody = responseEntity.getBody();
//        assertNotNull(errorBody);
//        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), errorBody.get("status"));
//        assertEquals(null, errorBody.get("message")); // Message should be null
//    }
}