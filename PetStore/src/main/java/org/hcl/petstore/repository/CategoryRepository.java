package org.hcl.petstore.repository;

import org.hcl.petstore.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category,Integer> {
    Optional<Category> findByNameIgnoreCase(String categoryName);
}