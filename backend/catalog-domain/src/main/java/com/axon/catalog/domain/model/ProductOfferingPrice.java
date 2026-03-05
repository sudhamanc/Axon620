package com.axon.catalog.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

/**
 * TMF 620 ProductOfferingPrice domain model.
 * Represents pricing for a product offering including recurring, one-time, usage, and volume tiers.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductOfferingPrice {
    private String id;
    private String href;
    private String name;
    private String description;
    private String version;
    private OffsetDateTime lastUpdate;
    private String lifecycleStatus;
    private OffsetDateTime validForStart;
    private OffsetDateTime validForEnd;

    private String priceType; // recurring, oneTime, usage
    private String recurringChargePeriodType; // monthly, weekly, yearly
    private int recurringChargePeriodLength;
    private boolean isBundle;
    private String percentage; // For percentage-based alterations

    // Price amount
    private BigDecimal amount;
    private String currency;

    // Unit of measure for usage pricing
    private String unitOfMeasure;

    // Price alterations (discounts, surcharges, taxes)
    private List<PriceAlteration> priceAlterations;

    // Volume tiers
    private List<PriceTier> priceTiers;

    // Tax items
    private List<TaxItem> taxItems;

    // Constraints and conditions
    private List<PriceCondition> conditions;

    // References
    private String productOfferingId;
    private List<String> constraintIds;

    private Map<String, Object> additionalProperties;

    private String createdBy;
    private OffsetDateTime createdAt;
    private String lastModifiedBy;
    private OffsetDateTime lastModifiedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PriceAlteration {
        private String id;
        private String name;
        private String description;
        private String alterationType; // discount, surcharge, allowance, penalty
        private String applicationDuration;
        private int priority;
        private String priceCondition;
        private String priceType;
        private String recurringChargePeriodType;
        private BigDecimal amount;
        private String currency;
        private BigDecimal percentage;
        private OffsetDateTime validForStart;
        private OffsetDateTime validForEnd;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PriceTier {
        private String id;
        private int tierMinQuantity;
        private int tierMaxQuantity;
        private BigDecimal amount;
        private String currency;
        private BigDecimal percentage;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TaxItem {
        private String taxCategory;
        private BigDecimal taxRate;
        private BigDecimal taxAmount;
        private String currency;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PriceCondition {
        private String conditionType; // commitment, volume, region, segment
        private String operator;
        private String value;
        private String description;
    }
}
