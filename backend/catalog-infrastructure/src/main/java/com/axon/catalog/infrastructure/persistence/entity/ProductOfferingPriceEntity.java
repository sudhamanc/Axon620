package com.axon.catalog.infrastructure.persistence.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "product_offering_price")
public class ProductOfferingPriceEntity {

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

    @Column(name = "price_type")
    private String priceType;

    @Column(name = "recurring_charge_period_type")
    private String recurringChargePeriodType;

    @Column(name = "recurring_charge_period_length")
    private int recurringChargePeriodLength;

    @Column(name = "is_bundle")
    private boolean isBundle;

    @Column(name = "percentage")
    private String percentage;

    @Column(name = "amount", precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(name = "currency")
    private String currency;

    @Column(name = "unit_of_measure")
    private String unitOfMeasure;

    @Type(JsonType.class)
    @Column(name = "price_alterations", columnDefinition = "jsonb")
    private List<Map<String, Object>> priceAlterations;

    @Type(JsonType.class)
    @Column(name = "price_tiers", columnDefinition = "jsonb")
    private List<Map<String, Object>> priceTiers;

    @Type(JsonType.class)
    @Column(name = "tax_items", columnDefinition = "jsonb")
    private List<Map<String, Object>> taxItems;

    @Type(JsonType.class)
    @Column(name = "conditions", columnDefinition = "jsonb")
    private List<Map<String, Object>> conditions;

    @Column(name = "product_offering_id")
    private String productOfferingId;

    @ElementCollection
    @CollectionTable(name = "product_offering_price_constraint_ids", joinColumns = @JoinColumn(name = "price_id"))
    @Column(name = "constraint_id")
    private List<String> constraintIds;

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
