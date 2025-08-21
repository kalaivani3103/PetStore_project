package org.hcl.petstore.responsestructure;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ResponseStructure<T> {
    private int status;
    private String message;
    private T body;
}
