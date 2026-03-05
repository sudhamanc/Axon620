package com.axon.catalog.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

/**
 * TMF 620 ProductSpecification domain model.
 * Defines the technical characteristics of a product (e.g., bandwidth, codec, resolution).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductSpecification {
    private String id;
    private String href;
    private String name;
    private String description;
    private String version;
    private OffsetDateTime lastUpdate;
    private String lifecycleStatus;
    private OffsetDateTime validForStart;
    private OffsetDateTime validForEnd;
    private String brand;
    private String productNumber;
    private String productType; // Internet, Voice, Video, Cloud, Security, Managed Services

    // Technical specifications
    private List<ProductSpecCharacteristic> productSpecCharacteristics;
    private List<ProductSpecRelationship> productSpecRelationships;
    private List<ResourceSpecificationRef> resourceSpecifications;
    private List<ServiceSpecificationRef> serviceSpecifications;

    private Map<String, Object> additionalProperties;

    private String createdBy;
    private OffsetDateTime createdAt;
    private String lastModifiedBy;
    private OffsetDateTime lastModifiedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductSpecCharacteristic {
        private String name;
        private String description;
        private String valueType;
        private boolean configurable;
        private int minCardinality;
        private int maxCardinality;
        private boolean isPackage;
        private boolean extensible;
        private String regex;
        private List<ProductSpecCharacteristicValue> values;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductSpecCharacteristicValue {
        private String valueType;
        private boolean isDefault;
        private Object value;
        private String unitOfMeasure;
        private Object valueFrom;
        private Object valueTo;
        private String rangeInterval;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductSpecRelationship {
        private String id;
        private String relationshipType;
        private String targetSpecId;
        private String targetSpecName;
        private OffsetDateTime validForStart;
        private OffsetDateTime validForEnd;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResourceSpecificationRef {
        private String id;
        private String name;
        private String href;
        private String version;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ServiceSpecificationRef {
        private String id;
        private String name;
        private String href;
        private String version;
    }
}
