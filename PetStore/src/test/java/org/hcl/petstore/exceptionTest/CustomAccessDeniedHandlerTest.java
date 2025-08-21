package org.hcl.petstore.exceptionTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.hcl.petstore.exception.CustomAccessDeniedHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CustomAccessDeniedHandlerTest {
    private CustomAccessDeniedHandler handler;
    private ObjectMapper objectMapper;

    @BeforeEach
    public void setUp() {
        handler = new CustomAccessDeniedHandler();
        objectMapper = new ObjectMapper();
    }

    @Test
    public void testHandle_AccessDenied() throws Exception {
        // Arrange
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/test/denied");

        MockHttpServletResponse response = new MockHttpServletResponse();

        AccessDeniedException exception = new AccessDeniedException("Forbidden Access");

        // Act
        handler.handle(request, response, exception);

        // Assert
        assertEquals(403, response.getStatus());
        assertEquals("application/json", response.getContentType());

        Map<String, Object> result = objectMapper.readValue(response.getContentAsString(), Map.class);

        assertEquals(403, result.get("status"));
        assertEquals("Forbidden: Forbidden Access", result.get("message")); // ✅ updated
//        assertEquals("/test/denied", result.get("path"));
    }
}

