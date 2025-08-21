package org.hcl.petstore.controller;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.hcl.petstore.dto.PetDto;
import org.hcl.petstore.dto.PetRequestDTO;
import org.hcl.petstore.service.PetService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/pets")
@AllArgsConstructor
public class PetController {

    private final PetService petService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<Object> create(@Valid @RequestBody PetRequestDTO petRequestJson) {
        return petService.create(petRequestJson);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getById(@PathVariable("id") Integer id) {
        return petService.getById(id);
    }

    @GetMapping
    public ResponseEntity<Object> getAll(@RequestParam(value="petStatus",required = false) String petStatus) {
        return petService.getAll(petStatus);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Object> updateById(@PathVariable("id") Integer id, @RequestBody PetDto petDto) {
        return petService.updateById(id, petDto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteById(@PathVariable("id") Integer id) {
        return petService.deleteById(id);
    }



    @PostMapping(value = "/petPhoto/{pid}", consumes = "multipart/form-data")
    @Operation(summary = "Upload a photo for a pet by ID")
    public ResponseEntity<Object> uploadPetPhoto(@RequestPart("file") MultipartFile file, @PathVariable("pid") int pid) {
        return petService.uploadPetPhoto(file, pid);
    }


}
