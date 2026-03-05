package com.axon.catalog.infrastructure.persistence.adapter;

import com.axon.catalog.domain.model.Category;
import com.axon.catalog.domain.port.out.CategoryRepository;
import com.axon.catalog.infrastructure.persistence.entity.CategoryEntity;
import com.axon.catalog.infrastructure.persistence.repository.JpaCategoryRepository;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@Component
public class CategoryRepositoryAdapter implements CategoryRepository {

    private final JpaCategoryRepository jpaRepository;

    public CategoryRepositoryAdapter(JpaCategoryRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Category save(Category category) {
        CategoryEntity entity = toEntity(category);
        CategoryEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Category> findById(String id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Category> findAll() {
        return jpaRepository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Category> findByParentId(String parentId) {
        return jpaRepository.findByParentCategoryId(parentId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Category> findRootCategories() {
        return jpaRepository.findByIsRootTrue().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(String id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(String id) {
        return jpaRepository.existsById(id);
    }

    private CategoryEntity toEntity(Category domain) {
        return CategoryEntity.builder()
                .id(domain.getId())
                .href(domain.getHref())
                .name(domain.getName())
                .description(domain.getDescription())
                .version(domain.getVersion())
                .lastUpdate(domain.getLastUpdate())
                .lifecycleStatus(domain.getLifecycleStatus())
                .validForStart(domain.getValidForStart())
                .validForEnd(domain.getValidForEnd())
                .isRoot(domain.isRoot())
                .parentCategoryId(domain.getParentCategoryId())
                .subCategoryIds(domain.getSubCategoryIds())
                .productOfferingIds(domain.getProductOfferingIds())
                .createdBy(domain.getCreatedBy())
                .createdAt(domain.getCreatedAt())
                .lastModifiedBy(domain.getLastModifiedBy())
                .lastModifiedAt(domain.getLastModifiedAt())
                .build();
    }

    private Category toDomain(CategoryEntity entity) {
        return Category.builder()
                .id(entity.getId())
                .href(entity.getHref())
                .name(entity.getName())
                .description(entity.getDescription())
                .version(entity.getVersion())
                .lastUpdate(entity.getLastUpdate())
                .lifecycleStatus(entity.getLifecycleStatus())
                .validForStart(entity.getValidForStart())
                .validForEnd(entity.getValidForEnd())
                .isRoot(entity.isRoot())
                .parentCategoryId(entity.getParentCategoryId())
                .subCategoryIds(entity.getSubCategoryIds())
                .productOfferingIds(entity.getProductOfferingIds())
                .createdBy(entity.getCreatedBy())
                .createdAt(entity.getCreatedAt())
                .lastModifiedBy(entity.getLastModifiedBy())
                .lastModifiedAt(entity.getLastModifiedAt())
                .build();
    }
}
