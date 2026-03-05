package com.axon.catalog.infrastructure.persistence.repository;

import com.axon.catalog.infrastructure.persistence.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaCategoryRepository extends JpaRepository<CategoryEntity, String> {

    List<CategoryEntity> findByParentCategoryId(String parentCategoryId);

    List<CategoryEntity> findByIsRootTrue();
}
