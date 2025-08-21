package org.hcl.petstore.exceptionTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.hcl.petstore.exception.CustomAuthenticationEntryPoint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.AuthenticationException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CustomAuthenticationEntryPointTest {
    private CustomAuthenticationEntryPoint entryPoint;
    private ObjectMapper objectMapper;

    @BeforeEach
    public void setUp() {
        entryPoint = new CustomAuthenticationEntryPoint();
        objectMapper = new ObjectMapper();
    }

    @Test
    public void testCommence_Unauthorized() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/test/unauth");

        MockHttpServletResponse response = new MockHttpServletResponse();

        AuthenticationException exception = new AuthenticationException("Unauthenticated") {};

        entryPoint.commence(request, response, exception);

        assertEquals(401, response.getStatus());
        assertEquals("application/json", response.getContentType());

        Map<String, Object> result = objectMapper.readValue(response.getContentAsString(), Map.class);

        assertEquals(401, result.get("status"));
        assertEquals("Unauthorized: Unauthenticated", result.get("message"));
//        assertEquals("/test/unauth", result.get("path"));
    }
}

