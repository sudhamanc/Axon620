package com.axon.catalog.infrastructure.persistence.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "product_offering")
public class ProductOfferingEntity {

    @Id
    @Column(name = "id", nullable = false)
    private String id;

    @Column(name = "href")
    private String href;

    @Column(name = "name")
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "version")
    private String version;

    @Column(name = "last_update")
    private OffsetDateTime lastUpdate;

    @Column(name = "lifecycle_status")
    private String lifecycleStatus;

    @Column(name = "valid_for_start")
    private OffsetDateTime validForStart;

    @Column(name = "valid_for_end")
    private OffsetDateTime validForEnd;

    @Column(name = "is_bundle")
    private boolean isBundle;

    @Column(name = "is_sellable")
    private boolean isSellable;

    @Column(name = "status_reason")
    private String statusReason;

    @Column(name = "catalog_id")
    private String catalogId;

    @ElementCollection
    @CollectionTable(name = "product_offering_category_ids", joinColumns = @JoinColumn(name = "offering_id"))
    @Column(name = "category_id")
    private List<String> categoryIds;

    @Column(name = "product_specification_id")
    private String productSpecificationId;

    @ElementCollection
    @CollectionTable(name = "product_offering_price_ids", joinColumns = @JoinColumn(name = "offering_id"))
    @Column(name = "price_id")
    private List<String> productOfferingPriceIds;

    @Type(JsonType.class)
    @Column(name = "bundled_product_offerings", columnDefinition = "jsonb")
    private List<Map<String, Object>> bundledProductOfferings;

    @Type(JsonType.class)
    @Column(name = "product_offering_relationships", columnDefinition = "jsonb")
    private List<Map<String, Object>> productOfferingRelationships;

    @Type(JsonType.class)
    @Column(name = "service_level_agreements", columnDefinition = "jsonb")
    private List<Map<String, Object>> serviceLevelAgreements;

    @ElementCollection
    @CollectionTable(name = "product_offering_channels", joinColumns = @JoinColumn(name = "offering_id"))
    @Column(name = "channel")
    private List<String> channels;

    @ElementCollection
    @CollectionTable(name = "product_offering_market_segments", joinColumns = @JoinColumn(name = "offering_id"))
    @Column(name = "market_segment")
    private List<String> marketSegments;

    @ElementCollection
    @CollectionTable(name = "product_offering_regions", joinColumns = @JoinColumn(name = "offering_id"))
    @Column(name = "region")
    private List<String> regions;

    @ElementCollection
    @CollectionTable(name = "product_offering_places", joinColumns = @JoinColumn(name = "offering_id"))
    @Column(name = "place")
    private List<String> places;

    @Type(JsonType.class)
    @Column(name = "characteristics", columnDefinition = "jsonb")
    private List<Map<String, Object>> characteristics;

    @Type(JsonType.class)
    @Column(name = "constraints", columnDefinition = "jsonb")
    private List<Map<String, Object>> constraints;

    @Type(JsonType.class)
    @Column(name = "additional_properties", columnDefinition = "jsonb")
    private Map<String, Object> additionalProperties;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @Column(name = "last_modified_by")
    private String lastModifiedBy;

    @Column(name = "last_modified_at")
    private OffsetDateTime lastModifiedAt;
}
