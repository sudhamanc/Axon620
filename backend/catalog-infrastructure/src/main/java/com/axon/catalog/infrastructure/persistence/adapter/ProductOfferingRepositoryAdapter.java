package com.axon.catalog.infrastructure.persistence.adapter;

import com.axon.catalog.domain.model.ProductOffering;
import com.axon.catalog.domain.model.ProductOffering.*;
import com.axon.catalog.domain.port.out.ProductOfferingRepository;
import com.axon.catalog.infrastructure.persistence.entity.ProductOfferingEntity;
import com.axon.catalog.infrastructure.persistence.repository.JpaProductOfferingRepository;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Repository
@Component
public class ProductOfferingRepositoryAdapter implements ProductOfferingRepository {

    private final JpaProductOfferingRepository jpaRepository;

    public ProductOfferingRepositoryAdapter(JpaProductOfferingRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ProductOffering save(ProductOffering offering) {
        ProductOfferingEntity entity = toEntity(offering);
        ProductOfferingEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<ProductOffering> findById(String id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<ProductOffering> findAll() {
        return jpaRepository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductOffering> findByCatalogId(String catalogId) {
        return jpaRepository.findByCatalogId(catalogId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductOffering> findByCategoryId(String categoryId) {
        return jpaRepository.findByCategoryId(categoryId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductOffering> findByLifecycleStatus(String status) {
        return jpaRepository.findByLifecycleStatus(status).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductOffering> findByNameContaining(String name) {
        return jpaRepository.findByNameContainingIgnoreCase(name).stream()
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

    private ProductOfferingEntity toEntity(ProductOffering domain) {
        return ProductOfferingEntity.builder()
                .id(domain.getId())
                .href(domain.getHref())
                .name(domain.getName())
                .description(domain.getDescription())
                .version(domain.getVersion())
                .lastUpdate(domain.getLastUpdate())
                .lifecycleStatus(domain.getLifecycleStatus())
                .validForStart(domain.getValidForStart())
                .validForEnd(domain.getValidForEnd())
                .isBundle(domain.isBundle())
                .isSellable(domain.isSellable())
                .statusReason(domain.getStatusReason())
                .catalogId(domain.getCatalogId())
                .categoryIds(domain.getCategoryIds())
                .productSpecificationId(domain.getProductSpecificationId())
                .productOfferingPriceIds(domain.getProductOfferingPriceIds())
                .bundledProductOfferings(mapBundledOfferingsToJson(domain.getBundledProductOfferings()))
                .productOfferingRelationships(mapRelationshipsToJson(domain.getProductOfferingRelationships()))
                .serviceLevelAgreements(mapSlasToJson(domain.getServiceLevelAgreements()))
                .channels(domain.getChannels())
                .marketSegments(domain.getMarketSegments())
                .regions(domain.getRegions())
                .places(domain.getPlaces())
                .characteristics(mapCharacteristicsToJson(domain.getCharacteristics()))
                .constraints(mapConstraintsToJson(domain.getConstraints()))
                .additionalProperties(domain.getAdditionalProperties())
                .createdBy(domain.getCreatedBy())
                .createdAt(domain.getCreatedAt())
                .lastModifiedBy(domain.getLastModifiedBy())
                .lastModifiedAt(domain.getLastModifiedAt())
                .build();
    }

    private ProductOffering toDomain(ProductOfferingEntity entity) {
        return ProductOffering.builder()
                .id(entity.getId())
                .href(entity.getHref())
                .name(entity.getName())
                .description(entity.getDescription())
                .version(entity.getVersion())
                .lastUpdate(entity.getLastUpdate())
                .lifecycleStatus(entity.getLifecycleStatus())
                .validForStart(entity.getValidForStart())
                .validForEnd(entity.getValidForEnd())
                .isBundle(entity.isBundle())
                .isSellable(entity.isSellable())
                .statusReason(entity.getStatusReason())
                .catalogId(entity.getCatalogId())
                .categoryIds(entity.getCategoryIds())
                .productSpecificationId(entity.getProductSpecificationId())
                .productOfferingPriceIds(entity.getProductOfferingPriceIds())
                .bundledProductOfferings(mapJsonToBundledOfferings(entity.getBundledProductOfferings()))
                .productOfferingRelationships(mapJsonToRelationships(entity.getProductOfferingRelationships()))
                .serviceLevelAgreements(mapJsonToSlas(entity.getServiceLevelAgreements()))
                .channels(entity.getChannels())
                .marketSegments(entity.getMarketSegments())
                .regions(entity.getRegions())
                .places(entity.getPlaces())
                .characteristics(mapJsonToCharacteristics(entity.getCharacteristics()))
                .constraints(mapJsonToConstraints(entity.getConstraints()))
                .additionalProperties(entity.getAdditionalProperties())
                .createdBy(entity.getCreatedBy())
                .createdAt(entity.getCreatedAt())
                .lastModifiedBy(entity.getLastModifiedBy())
                .lastModifiedAt(entity.getLastModifiedAt())
                .build();
    }

    // --- Bundled Product Offerings ---

    private List<Map<String, Object>> mapBundledOfferingsToJson(List<BundledProductOffering> items) {
        if (items == null) return null;
        return items.stream().map(item -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", item.getId());
            map.put("name", item.getName());
            map.put("lifecycleStatus", item.getLifecycleStatus());
            map.put("minQuantity", item.getMinQuantity());
            map.put("maxQuantity", item.getMaxQuantity());
            map.put("mandatory", item.isMandatory());
            return map;
        }).collect(Collectors.toList());
    }

    private List<BundledProductOffering> mapJsonToBundledOfferings(List<Map<String, Object>> jsonList) {
        if (jsonList == null) return null;
        return jsonList.stream().map(map -> BundledProductOffering.builder()
                .id((String) map.get("id"))
                .name((String) map.get("name"))
                .lifecycleStatus((String) map.get("lifecycleStatus"))
                .minQuantity(toInt(map.get("minQuantity")))
                .maxQuantity(toInt(map.get("maxQuantity")))
                .mandatory(toBool(map.get("mandatory")))
                .build()
        ).collect(Collectors.toList());
    }

    // --- Product Offering Relationships ---

    private List<Map<String, Object>> mapRelationshipsToJson(List<ProductOfferingRelationship> items) {
        if (items == null) return null;
        return items.stream().map(item -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", item.getId());
            map.put("relationshipType", item.getRelationshipType());
            map.put("targetOfferingId", item.getTargetOfferingId());
            map.put("targetOfferingName", item.getTargetOfferingName());
            map.put("validForStart", item.getValidForStart() != null ? item.getValidForStart().toString() : null);
            map.put("validForEnd", item.getValidForEnd() != null ? item.getValidForEnd().toString() : null);
            return map;
        }).collect(Collectors.toList());
    }

    private List<ProductOfferingRelationship> mapJsonToRelationships(List<Map<String, Object>> jsonList) {
        if (jsonList == null) return null;
        return jsonList.stream().map(map -> ProductOfferingRelationship.builder()
                .id((String) map.get("id"))
                .relationshipType((String) map.get("relationshipType"))
                .targetOfferingId((String) map.get("targetOfferingId"))
                .targetOfferingName((String) map.get("targetOfferingName"))
                .validForStart(parseOffsetDateTime(map.get("validForStart")))
                .validForEnd(parseOffsetDateTime(map.get("validForEnd")))
                .build()
        ).collect(Collectors.toList());
    }

    // --- Service Level Agreements ---

    private List<Map<String, Object>> mapSlasToJson(List<ServiceLevelAgreement> items) {
        if (items == null) return null;
        return items.stream().map(item -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", item.getId());
            map.put("name", item.getName());
            map.put("href", item.getHref());
            return map;
        }).collect(Collectors.toList());
    }

    private List<ServiceLevelAgreement> mapJsonToSlas(List<Map<String, Object>> jsonList) {
        if (jsonList == null) return null;
        return jsonList.stream().map(map -> ServiceLevelAgreement.builder()
                .id((String) map.get("id"))
                .name((String) map.get("name"))
                .href((String) map.get("href"))
                .build()
        ).collect(Collectors.toList());
    }

    // --- Characteristics ---

    private List<Map<String, Object>> mapCharacteristicsToJson(List<ProductOfferingCharacteristic> items) {
        if (items == null) return null;
        return items.stream().map(item -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("name", item.getName());
            map.put("description", item.getDescription());
            map.put("valueType", item.getValueType());
            map.put("value", item.getValue());
            map.put("minValue", item.getMinValue());
            map.put("maxValue", item.getMaxValue());
            map.put("configurable", item.isConfigurable());
            return map;
        }).collect(Collectors.toList());
    }

    private List<ProductOfferingCharacteristic> mapJsonToCharacteristics(List<Map<String, Object>> jsonList) {
        if (jsonList == null) return null;
        return jsonList.stream().map(map -> ProductOfferingCharacteristic.builder()
                .name((String) map.get("name"))
                .description((String) map.get("description"))
                .valueType((String) map.get("valueType"))
                .value(map.get("value"))
                .minValue(map.get("minValue"))
                .maxValue(map.get("maxValue"))
                .configurable(toBool(map.get("configurable")))
                .build()
        ).collect(Collectors.toList());
    }

    // --- Constraints ---

    private List<Map<String, Object>> mapConstraintsToJson(List<ConstraintRef> items) {
        if (items == null) return null;
        return items.stream().map(item -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", item.getId());
            map.put("name", item.getName());
            map.put("version", item.getVersion());
            map.put("constraintType", item.getConstraintType());
            return map;
        }).collect(Collectors.toList());
    }

    private List<ConstraintRef> mapJsonToConstraints(List<Map<String, Object>> jsonList) {
        if (jsonList == null) return null;
        return jsonList.stream().map(map -> ConstraintRef.builder()
                .id((String) map.get("id"))
                .name((String) map.get("name"))
                .version((String) map.get("version"))
                .constraintType((String) map.get("constraintType"))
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
