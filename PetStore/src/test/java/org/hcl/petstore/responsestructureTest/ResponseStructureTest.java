package org.hcl.petstore.responsestructureTest;

import org.hcl.petstore.responsestructure.ResponseStructure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class ResponseStructureTest {

    private ResponseStructure<String> response;

    @BeforeEach
    void setUp() {
        response = ResponseStructure.<String>builder()
                .status(200)
                .message("Success")
                .body("Data Loaded")
                .build();
    }

    @Test
    void testAllArgsConstructorAndGetters() {
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(response.getMessage()).isEqualTo("Success");
        assertThat(response.getBody()).isEqualTo("Data Loaded");
    }

    @Test
    void testSettersAndNoArgsConstructor() {
        ResponseStructure<String> resp = new ResponseStructure<>();
        resp.setStatus(404);
        resp.setMessage("Not Found");
        resp.setBody("No Data");

        assertThat(resp.getStatus()).isEqualTo(404);
        assertThat(resp.getMessage()).isEqualTo("Not Found");
        assertThat(resp.getBody()).isEqualTo("No Data");
    }

    @Test
    void testBuilderPattern() {
        ResponseStructure<Integer> intResponse = ResponseStructure.<Integer>builder()
                .status(201)
                .message("Created")
                .body(12345)
                .build();

        assertThat(intResponse.getStatus()).isEqualTo(201);
        assertThat(intResponse.getMessage()).isEqualTo("Created");
        assertThat(intResponse.getBody()).isEqualTo(12345);
    }
}

