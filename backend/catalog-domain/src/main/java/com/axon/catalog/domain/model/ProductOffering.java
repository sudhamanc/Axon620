package com.axon.catalog.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

/**
 * TMF 620 ProductOffering domain model.
 * Represents a sellable product in the Cable MSO B2B catalog (Internet, Voice, Video, bundles).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductOffering {
    private String id;
    private String href;
    private String name;
    private String description;
    private String version;
    private OffsetDateTime lastUpdate;
    private String lifecycleStatus;
    private OffsetDateTime validForStart;
    private OffsetDateTime validForEnd;
    private boolean isBundle;
    private boolean isSellable;
    private String statusReason;

    // References
    private String catalogId;
    private List<String> categoryIds;
    private String productSpecificationId;
    private List<String> productOfferingPriceIds;

    // Bundle composition
    private List<BundledProductOffering> bundledProductOfferings;

    // Product offering relationships (requires, excludes, etc.)
    private List<ProductOfferingRelationship> productOfferingRelationships;

    // Service level agreements
    private List<ServiceLevelAgreement> serviceLevelAgreements;

    // MSO-specific: channel, market segment, region
    private List<String> channels;
    private List<String> marketSegments;
    private List<String> regions;
    private List<String> places;

    // Characteristics and constraints
    private List<ProductOfferingCharacteristic> characteristics;
    private List<ConstraintRef> constraints;

    private Map<String, Object> additionalProperties;

    // Audit
    private String createdBy;
    private OffsetDateTime createdAt;
    private String lastModifiedBy;
    private OffsetDateTime lastModifiedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BundledProductOffering {
        private String id;
        private String name;
        private String lifecycleStatus;
        private int minQuantity;
        private int maxQuantity;
        private boolean mandatory;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductOfferingRelationship {
        private String id;
        private String relationshipType; // requires, excludes, dependency, migration
        private String targetOfferingId;
        private String targetOfferingName;
        private OffsetDateTime validForStart;
        private OffsetDateTime validForEnd;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ServiceLevelAgreement {
        private String id;
        private String name;
        private String href;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductOfferingCharacteristic {
        private String name;
        private String description;
        private String valueType;
        private Object value;
        private Object minValue;
        private Object maxValue;
        private boolean configurable;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConstraintRef {
        private String id;
        private String name;
        private String version;
        private String constraintType;
    }
}
