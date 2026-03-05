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
@Table(name = "product_specification")
public class ProductSpecificationEntity {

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

    @Column(name = "brand")
    private String brand;

    @Column(name = "product_number")
    private String productNumber;

    @Column(name = "product_type")
    private String productType;

    @Type(JsonType.class)
    @Column(name = "product_spec_characteristics", columnDefinition = "jsonb")
    private List<Map<String, Object>> productSpecCharacteristics;

    @Type(JsonType.class)
    @Column(name = "product_spec_relationships", columnDefinition = "jsonb")
    private List<Map<String, Object>> productSpecRelationships;

    @Type(JsonType.class)
    @Column(name = "resource_specifications", columnDefinition = "jsonb")
    private List<Map<String, Object>> resourceSpecifications;

    @Type(JsonType.class)
    @Column(name = "service_specifications", columnDefinition = "jsonb")
    private List<Map<String, Object>> serviceSpecifications;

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
