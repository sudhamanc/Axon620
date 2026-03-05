package com.axon.catalog.infrastructure.persistence.adapter;

import com.axon.catalog.domain.model.ProductCatalog;
import com.axon.catalog.domain.model.common.RelatedParty;
import com.axon.catalog.domain.port.out.ProductCatalogRepository;
import com.axon.catalog.infrastructure.persistence.entity.ProductCatalogEntity;
import com.axon.catalog.infrastructure.persistence.repository.JpaProductCatalogRepository;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.stream.Collectors;

@Repository
@Component
public class ProductCatalogRepositoryAdapter implements ProductCatalogRepository {

    private final JpaProductCatalogRepository jpaRepository;

    public ProductCatalogRepositoryAdapter(JpaProductCatalogRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ProductCatalog save(ProductCatalog catalog) {
        ProductCatalogEntity entity = toEntity(catalog);
        ProductCatalogEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<ProductCatalog> findById(String id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<ProductCatalog> findAll() {
        return jpaRepository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductCatalog> findByLifecycleStatus(String status) {
        return jpaRepository.findByLifecycleStatus(status).stream()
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

    private ProductCatalogEntity toEntity(ProductCatalog domain) {
        return ProductCatalogEntity.builder()
                .id(domain.getId())
                .href(domain.getHref())
                .name(domain.getName())
                .description(domain.getDescription())
                .version(domain.getVersion())
                .lastUpdate(domain.getLastUpdate())
                .lifecycleStatus(domain.getLifecycleStatus())
                .validForStart(domain.getValidForStart())
                .validForEnd(domain.getValidForEnd())
                .catalogType(domain.getCatalogType())
                .categoryIds(domain.getCategoryIds())
                .relatedParties(mapRelatedPartiesToJson(domain.getRelatedParties()))
                .additionalProperties(domain.getAdditionalProperties())
                .createdBy(domain.getCreatedBy())
                .createdAt(domain.getCreatedAt())
                .lastModifiedBy(domain.getLastModifiedBy())
                .lastModifiedAt(domain.getLastModifiedAt())
                .build();
    }

    private ProductCatalog toDomain(ProductCatalogEntity entity) {
        return ProductCatalog.builder()
                .id(entity.getId())
                .href(entity.getHref())
                .name(entity.getName())
                .description(entity.getDescription())
                .version(entity.getVersion())
                .lastUpdate(entity.getLastUpdate())
                .lifecycleStatus(entity.getLifecycleStatus())
                .validForStart(entity.getValidForStart())
                .validForEnd(entity.getValidForEnd())
                .catalogType(entity.getCatalogType())
                .categoryIds(entity.getCategoryIds())
                .relatedParties(mapJsonToRelatedParties(entity.getRelatedParties()))
                .additionalProperties(entity.getAdditionalProperties())
                .createdBy(entity.getCreatedBy())
                .createdAt(entity.getCreatedAt())
                .lastModifiedBy(entity.getLastModifiedBy())
                .lastModifiedAt(entity.getLastModifiedAt())
                .build();
    }

    private List<Map<String, Object>> mapRelatedPartiesToJson(List<RelatedParty> parties) {
        if (parties == null) return null;
        return parties.stream().map(p -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", p.getId());
            map.put("href", p.getHref());
            map.put("name", p.getName());
            map.put("role", p.getRole());
            map.put("atReferredType", p.getAtReferredType());
            return map;
        }).collect(Collectors.toList());
    }

    private List<RelatedParty> mapJsonToRelatedParties(List<Map<String, Object>> jsonList) {
        if (jsonList == null) return null;
        return jsonList.stream().map(map -> RelatedParty.builder()
                .id((String) map.get("id"))
                .href((String) map.get("href"))
                .name((String) map.get("name"))
                .role((String) map.get("role"))
                .atReferredType((String) map.get("atReferredType"))
                .build()
        ).collect(Collectors.toList());
    }
}
