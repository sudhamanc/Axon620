package com.axon.catalog.infrastructure.persistence.adapter;

import com.axon.catalog.domain.model.ProductOfferingPrice;
import com.axon.catalog.domain.model.ProductOfferingPrice.*;
import com.axon.catalog.domain.port.out.ProductOfferingPriceRepository;
import com.axon.catalog.infrastructure.persistence.entity.ProductOfferingPriceEntity;
import com.axon.catalog.infrastructure.persistence.repository.JpaProductOfferingPriceRepository;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Repository
@Component
public class ProductOfferingPriceRepositoryAdapter implements ProductOfferingPriceRepository {

    private final JpaProductOfferingPriceRepository jpaRepository;

    public ProductOfferingPriceRepositoryAdapter(JpaProductOfferingPriceRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ProductOfferingPrice save(ProductOfferingPrice price) {
        ProductOfferingPriceEntity entity = toEntity(price);
        ProductOfferingPriceEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<ProductOfferingPrice> findById(String id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<ProductOfferingPrice> findAll() {
        return jpaRepository.findAll().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductOfferingPrice> findByProductOfferingId(String offeringId) {
        return jpaRepository.findByProductOfferingId(offeringId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProductOfferingPrice> findByPriceType(String priceType) {
        return jpaRepository.findByPriceType(priceType).stream()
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

    private ProductOfferingPriceEntity toEntity(ProductOfferingPrice domain) {
        return ProductOfferingPriceEntity.builder()
                .id(domain.getId())
                .href(domain.getHref())
                .name(domain.getName())
                .description(domain.getDescription())
                .version(domain.getVersion())
                .lastUpdate(domain.getLastUpdate())
                .lifecycleStatus(domain.getLifecycleStatus())
                .validForStart(domain.getValidForStart())
                .validForEnd(domain.getValidForEnd())
                .priceType(domain.getPriceType())
                .recurringChargePeriodType(domain.getRecurringChargePeriodType())
                .recurringChargePeriodLength(domain.getRecurringChargePeriodLength())
                .isBundle(domain.isBundle())
                .percentage(domain.getPercentage())
                .amount(domain.getAmount())
                .currency(domain.getCurrency())
                .unitOfMeasure(domain.getUnitOfMeasure())
                .priceAlterations(mapAlterationsToJson(domain.getPriceAlterations()))
                .priceTiers(mapTiersToJson(domain.getPriceTiers()))
                .taxItems(mapTaxItemsToJson(domain.getTaxItems()))
                .conditions(mapConditionsToJson(domain.getConditions()))
                .productOfferingId(domain.getProductOfferingId())
                .constraintIds(domain.getConstraintIds())
                .additionalProperties(domain.getAdditionalProperties())
                .createdBy(domain.getCreatedBy())
                .createdAt(domain.getCreatedAt())
                .lastModifiedBy(domain.getLastModifiedBy())
                .lastModifiedAt(domain.getLastModifiedAt())
                .build();
    }

    private ProductOfferingPrice toDomain(ProductOfferingPriceEntity entity) {
        return ProductOfferingPrice.builder()
                .id(entity.getId())
                .href(entity.getHref())
                .name(entity.getName())
                .description(entity.getDescription())
                .version(entity.getVersion())
                .lastUpdate(entity.getLastUpdate())
                .lifecycleStatus(entity.getLifecycleStatus())
                .validForStart(entity.getValidForStart())
                .validForEnd(entity.getValidForEnd())
                .priceType(entity.getPriceType())
                .recurringChargePeriodType(entity.getRecurringChargePeriodType())
                .recurringChargePeriodLength(entity.getRecurringChargePeriodLength())
                .isBundle(entity.isBundle())
                .percentage(entity.getPercentage())
                .amount(entity.getAmount())
                .currency(entity.getCurrency())
                .unitOfMeasure(entity.getUnitOfMeasure())
                .priceAlterations(mapJsonToAlterations(entity.getPriceAlterations()))
                .priceTiers(mapJsonToTiers(entity.getPriceTiers()))
                .taxItems(mapJsonToTaxItems(entity.getTaxItems()))
                .conditions(mapJsonToConditions(entity.getConditions()))
                .productOfferingId(entity.getProductOfferingId())
                .constraintIds(entity.getConstraintIds())
                .additionalProperties(entity.getAdditionalProperties())
                .createdBy(entity.getCreatedBy())
                .createdAt(entity.getCreatedAt())
                .lastModifiedBy(entity.getLastModifiedBy())
                .lastModifiedAt(entity.getLastModifiedAt())
                .build();
    }

    // --- PriceAlteration ---

    private List<Map<String, Object>> mapAlterationsToJson(List<PriceAlteration> items) {
        if (items == null) return null;
        return items.stream().map(item -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", item.getId());
            map.put("name", item.getName());
            map.put("description", item.getDescription());
            map.put("alterationType", item.getAlterationType());
            map.put("applicationDuration", item.getApplicationDuration());
            map.put("priority", item.getPriority());
            map.put("priceCondition", item.getPriceCondition());
            map.put("priceType", item.getPriceType());
            map.put("recurringChargePeriodType", item.getRecurringChargePeriodType());
            map.put("amount", item.getAmount() != null ? item.getAmount().toString() : null);
            map.put("currency", item.getCurrency());
            map.put("percentage", item.getPercentage() != null ? item.getPercentage().toString() : null);
            map.put("validForStart", item.getValidForStart() != null ? item.getValidForStart().toString() : null);
            map.put("validForEnd", item.getValidForEnd() != null ? item.getValidForEnd().toString() : null);
            return map;
        }).collect(Collectors.toList());
    }

    private List<PriceAlteration> mapJsonToAlterations(List<Map<String, Object>> jsonList) {
        if (jsonList == null) return null;
        return jsonList.stream().map(map -> PriceAlteration.builder()
                .id((String) map.get("id"))
                .name((String) map.get("name"))
                .description((String) map.get("description"))
                .alterationType((String) map.get("alterationType"))
                .applicationDuration((String) map.get("applicationDuration"))
                .priority(toInt(map.get("priority")))
                .priceCondition((String) map.get("priceCondition"))
                .priceType((String) map.get("priceType"))
                .recurringChargePeriodType((String) map.get("recurringChargePeriodType"))
                .amount(toBigDecimal(map.get("amount")))
                .currency((String) map.get("currency"))
                .percentage(toBigDecimal(map.get("percentage")))
                .validForStart(parseOffsetDateTime(map.get("validForStart")))
                .validForEnd(parseOffsetDateTime(map.get("validForEnd")))
                .build()
        ).collect(Collectors.toList());
    }

    // --- PriceTier ---

    private List<Map<String, Object>> mapTiersToJson(List<PriceTier> items) {
        if (items == null) return null;
        return items.stream().map(item -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", item.getId());
            map.put("tierMinQuantity", item.getTierMinQuantity());
            map.put("tierMaxQuantity", item.getTierMaxQuantity());
            map.put("amount", item.getAmount() != null ? item.getAmount().toString() : null);
            map.put("currency", item.getCurrency());
            map.put("percentage", item.getPercentage() != null ? item.getPercentage().toString() : null);
            return map;
        }).collect(Collectors.toList());
    }

    private List<PriceTier> mapJsonToTiers(List<Map<String, Object>> jsonList) {
        if (jsonList == null) return null;
        return jsonList.stream().map(map -> PriceTier.builder()
                .id((String) map.get("id"))
                .tierMinQuantity(toInt(map.get("tierMinQuantity")))
                .tierMaxQuantity(toInt(map.get("tierMaxQuantity")))
                .amount(toBigDecimal(map.get("amount")))
                .currency((String) map.get("currency"))
                .percentage(toBigDecimal(map.get("percentage")))
                .build()
        ).collect(Collectors.toList());
    }

    // --- TaxItem ---

    private List<Map<String, Object>> mapTaxItemsToJson(List<TaxItem> items) {
        if (items == null) return null;
        return items.stream().map(item -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("taxCategory", item.getTaxCategory());
            map.put("taxRate", item.getTaxRate() != null ? item.getTaxRate().toString() : null);
            map.put("taxAmount", item.getTaxAmount() != null ? item.getTaxAmount().toString() : null);
            map.put("currency", item.getCurrency());
            return map;
        }).collect(Collectors.toList());
    }

    private List<TaxItem> mapJsonToTaxItems(List<Map<String, Object>> jsonList) {
        if (jsonList == null) return null;
        return jsonList.stream().map(map -> TaxItem.builder()
                .taxCategory((String) map.get("taxCategory"))
                .taxRate(toBigDecimal(map.get("taxRate")))
                .taxAmount(toBigDecimal(map.get("taxAmount")))
                .currency((String) map.get("currency"))
                .build()
        ).collect(Collectors.toList());
    }

    // --- PriceCondition ---

    private List<Map<String, Object>> mapConditionsToJson(List<PriceCondition> items) {
        if (items == null) return null;
        return items.stream().map(item -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("conditionType", item.getConditionType());
            map.put("operator", item.getOperator());
            map.put("value", item.getValue());
            map.put("description", item.getDescription());
            return map;
        }).collect(Collectors.toList());
    }

    private List<PriceCondition> mapJsonToConditions(List<Map<String, Object>> jsonList) {
        if (jsonList == null) return null;
        return jsonList.stream().map(map -> PriceCondition.builder()
                .conditionType((String) map.get("conditionType"))
                .operator((String) map.get("operator"))
                .value((String) map.get("value"))
                .description((String) map.get("description"))
                .build()
        ).collect(Collectors.toList());
    }

    // --- Utility methods ---

    private int toInt(Object value) {
        if (value == null) return 0;
        if (value instanceof Number) return ((Number) value).intValue();
        return Integer.parseInt(value.toString());
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) return null;
        if (value instanceof BigDecimal) return (BigDecimal) value;
        if (value instanceof Number) return BigDecimal.valueOf(((Number) value).doubleValue());
        return new BigDecimal(value.toString());
    }

    private OffsetDateTime parseOffsetDateTime(Object value) {
        if (value == null) return null;
        if (value instanceof OffsetDateTime) return (OffsetDateTime) value;
        return OffsetDateTime.parse(value.toString());
    }
}
