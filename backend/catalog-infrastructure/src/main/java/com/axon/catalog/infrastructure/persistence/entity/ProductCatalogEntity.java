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
@Table(name = "product_catalog")
public class ProductCatalogEntity {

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

    @Column(name = "catalog_type")
    private String catalogType;

    @ElementCollection
    @CollectionTable(name = "product_catalog_category_ids", joinColumns = @JoinColumn(name = "catalog_id"))
    @Column(name = "category_id")
    private List<String> categoryIds;

    @Type(JsonType.class)
    @Column(name = "related_parties", columnDefinition = "jsonb")
    private List<Map<String, Object>> relatedParties;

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
