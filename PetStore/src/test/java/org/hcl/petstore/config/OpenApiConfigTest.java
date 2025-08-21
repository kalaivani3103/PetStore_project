package org.hcl.petstore.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenApiConfigTest {

    private OpenApiConfig openApiConfig;

    @BeforeEach
    void setUp() {
        openApiConfig = new OpenApiConfig();
    }
    @Test
    void testCustomOpenAPI_ConfigurationDetails() {
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        assertNotNull(openAPI, "OpenAPI object should not be null");

        Info info = openAPI.getInfo();
        assertNotNull(info, "Info object should not be null");
        assertEquals("Pet Store API", info.getTitle(), "API title should match");
        assertEquals("v1", info.getVersion(), "API version should match");

        assertNotNull(openAPI.getSecurity(), "Security requirements list should not be null");
        assertEquals(1, openAPI.getSecurity().size(), "There should be exactly one security requirement");
        SecurityRequirement securityRequirement = openAPI.getSecurity().get(0);
        assertNotNull(securityRequirement, "Security requirement should not be null");
        assertEquals(1, securityRequirement.size(), "There should be one security scheme in the requirement");
        assertTrue(securityRequirement.containsKey("bearerAuth"), "Security requirement should contain 'bearerAuth'");

        assertNotNull(openAPI.getComponents(), "Components object should not be null");
        assertNotNull(openAPI.getComponents().getSecuritySchemes(), "Security schemes map should not be null");
        assertEquals(1, openAPI.getComponents().getSecuritySchemes().size(), "There should be exactly one security scheme defined");
        assertTrue(openAPI.getComponents().getSecuritySchemes().containsKey("bearerAuth"), "Security schemes map should contain 'bearerAuth'");

        SecurityScheme securityScheme = openAPI.getComponents().getSecuritySchemes().get("bearerAuth");
        assertNotNull(securityScheme, "BearerAuth security scheme should not be null");
        assertEquals(SecurityScheme.Type.HTTP, securityScheme.getType(), "Security scheme type should be HTTP");
        assertEquals("bearer", securityScheme.getScheme(), "Security scheme should be 'bearer'");
        assertEquals("JWT", securityScheme.getBearerFormat(), "Bearer format should be 'JWT'");
    }

    @Test
    void testCustomOpenAPI_NoUnexpectedSecuritySchemes() {
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        assertNotNull(openAPI.getComponents(), "Components object should not be null");
        assertNotNull(openAPI.getComponents().getSecuritySchemes(), "Security schemes map should not be null");
        assertEquals(1, openAPI.getComponents().getSecuritySchemes().size(), "Only one security scheme ('bearerAuth') should be defined");
    }

    @Test
    void testCustomOpenAPI_MandatoryFieldsNotNull() {
        OpenAPI openAPI = openApiConfig.customOpenAPI();

        assertNotNull(openAPI, "OpenAPI object must be instantiated.");
        assertNotNull(openAPI.getInfo(), "Info object must be set.");
        assertNotNull(openAPI.getSecurity(), "Security requirements list must be present.");
        assertNotNull(openAPI.getComponents(), "Components must be present.");
        assertNotNull(openAPI.getComponents().getSecuritySchemes(), "Security schemes map must be present in components.");
    }
}