package com.axon.catalog.domain.port.out;

import com.axon.catalog.domain.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {
    Category save(Category category);
    Optional<Category> findById(String id);
    List<Category> findAll();
    List<Category> findByParentId(String parentId);
    List<Category> findRootCategories();
    void deleteById(String id);
    boolean existsById(String id);
}
