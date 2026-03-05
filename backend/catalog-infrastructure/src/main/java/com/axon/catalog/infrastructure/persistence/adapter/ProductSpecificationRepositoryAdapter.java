package com.axon.catalog.infrastructure.persistence.adapter;

import com.axon.catalog.domain.model.ProductSpecification;
import com.axon.catalog.domain.model.ProductSpecification.*;
import com.axon.catalog.domain.port.out.ProductSpecificationRepository;
import com.axon.catalog.infrastructure.persistence.entity.ProductSpecificationEntity;
import com.axon.catalog.infrastructure.persistence.repository.JpaProductSpecificationRepository;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Repository
@Component
public class ProductSpecificationRepositoryAdapter implements ProductSpecificationRepository {

    private final JpaProductSpecificationRepository jpaRepository;

    public ProductSpecificationRepositoryAdapter(JpaProductSpecificationRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ProductSpecification save(ProductSpecification spec) {
        ProductSpecificationEntity entity = toEntity(spec);
        ProductSpecificationEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<ProductSpecification> findById(String id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<ProductSpecification> findAll() {
        return jpaRepository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductSpecification> findByProductType(String productType) {
        return jpaRepository.findByProductType(productType).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductSpecification> findByLifecycleStatus(String status) {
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

    private ProductSpecificationEntity toEntity(ProductSpecification domain) {
        return ProductSpecificationEntity.builder()
                .id(domain.getId())
                .href(domain.getHref())
                .name(domain.getName())
                .description(domain.getDescription())
                .version(domain.getVersion())
                .lastUpdate(domain.getLastUpdate())
                .lifecycleStatus(domain.getLifecycleStatus())
                .validForStart(domain.getValidForStart())
                .validForEnd(domain.getValidForEnd())
                .brand(domain.getBrand())
                .productNumber(domain.getProductNumber())
                .productType(domain.getProductType())
                .productSpecCharacteristics(mapCharacteristicsToJson(domain.getProductSpecCharacteristics()))
                .productSpecRelationships(mapRelationshipsToJson(domain.getProductSpecRelationships()))
                .resourceSpecifications(mapResourceSpecsToJson(domain.getResourceSpecifications()))
                .serviceSpecifications(mapServiceSpecsToJson(domain.getServiceSpecifications()))
                .additionalProperties(domain.getAdditionalProperties())
                .createdBy(domain.getCreatedBy())
                .createdAt(domain.getCreatedAt())
                .lastModifiedBy(domain.getLastModifiedBy())
                .lastModifiedAt(domain.getLastModifiedAt())
                .build();
    }

    private ProductSpecification toDomain(ProductSpecificationEntity entity) {
        return ProductSpecification.builder()
                .id(entity.getId())
                .href(entity.getHref())
                .name(entity.getName())
                .description(entity.getDescription())
                .version(entity.getVersion())
                .lastUpdate(entity.getLastUpdate())
                .lifecycleStatus(entity.getLifecycleStatus())
                .validForStart(entity.getValidForStart())
                .validForEnd(entity.getValidForEnd())
                .brand(entity.getBrand())
                .productNumber(entity.getProductNumber())
                .productType(entity.getProductType())
                .productSpecCharacteristics(mapJsonToCharacteristics(entity.getProductSpecCharacteristics()))
                .productSpecRelationships(mapJsonToRelationships(entity.getProductSpecRelationships()))
                .resourceSpecifications(mapJsonToResourceSpecs(entity.getResourceSpecifications()))
                .serviceSpecifications(mapJsonToServiceSpecs(entity.getServiceSpecifications()))
                .additionalProperties(entity.getAdditionalProperties())
                .createdBy(entity.getCreatedBy())
                .createdAt(entity.getCreatedAt())
                .lastModifiedBy(entity.getLastModifiedBy())
                .lastModifiedAt(entity.getLastModifiedAt())
                .build();
    }

    // --- ProductSpecCharacteristic ---

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> mapCharacteristicsToJson(List<ProductSpecCharacteristic> items) {
        if (items == null) return null;
        return items.stream().map(item -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("name", item.getName());
            map.put("description", item.getDescription());
            map.put("valueType", item.getValueType());
            map.put("configurable", item.isConfigurable());
            map.put("minCardinality", item.getMinCardinality());
            map.put("maxCardinality", item.getMaxCardinality());
            map.put("isPackage", item.isPackage());
            map.put("extensible", item.isExtensible());
            map.put("regex", item.getRegex());
            map.put("values", mapCharValueToJson(item.getValues()));
            return map;
        }).collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    private List<ProductSpecCharacteristic> mapJsonToCharacteristics(List<Map<String, Object>> jsonList) {
        if (jsonList == null) return null;
        return jsonList.stream().map(map -> ProductSpecCharacteristic.builder()
                .name((String) map.get("name"))
                .description((String) map.get("description"))
                .valueType((String) map.get("valueType"))
                .configurable(toBool(map.get("configurable")))
                .minCardinality(toInt(map.get("minCardinality")))
                .maxCardinality(toInt(map.get("maxCardinality")))
                .isPackage(toBool(map.get("isPackage")))
                .extensible(toBool(map.get("extensible")))
                .regex((String) map.get("regex"))
                .values(mapJsonToCharValues((List<Map<String, Object>>) map.get("values")))
                .build()
        ).collect(Collectors.toList());
    }

    private List<Map<String, Object>> mapCharValueToJson(List<ProductSpecCharacteristicValue> values) {
        if (values == null) return null;
        return values.stream().map(v -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("valueType", v.getValueType());
            map.put("isDefault", v.isDefault());
            map.put("value", v.getValue());
            map.put("unitOfMeasure", v.getUnitOfMeasure());
            map.put("valueFrom", v.getValueFrom());
            map.put("valueTo", v.getValueTo());
            map.put("rangeInterval", v.getRangeInterval());
            return map;
        }).collect(Collectors.toList());
    }

    private List<ProductSpecCharacteristicValue> mapJsonToCharValues(List<Map<String, Object>> jsonList) {
        if (jsonList == null) return null;
        return jsonList.stream().map(map -> ProductSpecCharacteristicValue.builder()
                .valueType((String) map.get("valueType"))
                .isDefault(toBool(map.get("isDefault")))
                .value(map.get("value"))
                .unitOfMeasure((String) map.get("unitOfMeasure"))
                .valueFrom(map.get("valueFrom"))
                .valueTo(map.get("valueTo"))
                .rangeInterval((String) map.get("rangeInterval"))
                .build()
        ).collect(Collectors.toList());
    }

    // --- ProductSpecRelationship ---

    private List<Map<String, Object>> mapRelationshipsToJson(List<ProductSpecRelationship> items) {
        if (items == null) return null;
        return items.stream().map(item -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", item.getId());
            map.put("relationshipType", item.getRelationshipType());
            map.put("targetSpecId", item.getTargetSpecId());
            map.put("targetSpecName", item.getTargetSpecName());
            map.put("validForStart", item.getValidForStart() != null ? item.getValidForStart().toString() : null);
            map.put("validForEnd", item.getValidForEnd() != null ? item.getValidForEnd().toString() : null);
            return map;
        }).collect(Collectors.toList());
    }

    private List<ProductSpecRelationship> mapJsonToRelationships(List<Map<String, Object>> jsonList) {
        if (jsonList == null) return null;
        return jsonList.stream().map(map -> ProductSpecRelationship.builder()
                .id((String) map.get("id"))
                .relationshipType((String) map.get("relationshipType"))
                .targetSpecId((String) map.get("targetSpecId"))
                .targetSpecName((String) map.get("targetSpecName"))
                .validForStart(parseOffsetDateTime(map.get("validForStart")))
                .validForEnd(parseOffsetDateTime(map.get("validForEnd")))
                .build()
        ).collect(Collectors.toList());
    }

    // --- ResourceSpecificationRef ---

    private List<Map<String, Object>> mapResourceSpecsToJson(List<ResourceSpecificationRef> items) {
        if (items == null) return null;
        return items.stream().map(item -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", item.getId());
            map.put("name", item.getName());
            map.put("href", item.getHref());
            map.put("version", item.getVersion());
            return map;
        }).collect(Collectors.toList());
    }

    private List<ResourceSpecificationRef> mapJsonToResourceSpecs(List<Map<String, Object>> jsonList) {
        if (jsonList == null) return null;
        return jsonList.stream().map(map -> ResourceSpecificationRef.builder()
                .id((String) map.get("id"))
                .name((String) map.get("name"))
                .href((String) map.get("href"))
                .version((String) map.get("version"))
                .build()
        ).collect(Collectors.toList());
    }

    // --- ServiceSpecificationRef ---

    private List<Map<String, Object>> mapServiceSpecsToJson(List<ServiceSpecificationRef> items) {
        if (items == null) return null;
        return items.stream().map(item -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", item.getId());
            map.put("name", item.getName());
            map.put("href", item.getHref());
            map.put("version", item.getVersion());
            return map;
        }).collect(Collectors.toList());
    }

    private List<ServiceSpecificationRef> mapJsonToServiceSpecs(List<Map<String, Object>> jsonList) {
        if (jsonList == null) return null;
        return jsonList.stream().map(map -> ServiceSpecificationRef.builder()
                .id((String) map.get("id"))
                .name((String) map.get("name"))
                .href((String) map.get("href"))
                .version((String) map.get("version"))
                .build()
        ).collect(Collectors.toList());
    }

    // --- Utility methods ---

    private int toInt(Object value) {
        if (value == null) return 0;
        if (value instanceof Number) return ((Number) value).intValue();
        return Integer.parseInt(value.toString());
    }

    private boolean toBool(Object value) {
        if (value == null) return false;
        if (value instanceof Boolean) return (Boolean) value;
        return Boolean.parseBoolean(value.toString());
    }

    private OffsetDateTime parseOffsetDateTime(Object value) {
        if (value == null) return null;
        if (value instanceof OffsetDateTime) return (OffsetDateTime) value;
        return OffsetDateTime.parse(value.toString());
    }
}
