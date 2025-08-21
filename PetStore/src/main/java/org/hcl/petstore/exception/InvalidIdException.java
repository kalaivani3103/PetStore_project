package org.hcl.petstore.exception;

import lombok.*;

@EqualsAndHashCode(callSuper = true) // include the fields from the superclass
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvalidIdException extends RuntimeException{
    private String message;
    @Override
    public String getMessage() {
        return message;
    }
}
