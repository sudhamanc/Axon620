package com.axon.catalog.domain.model;

import com.axon.catalog.domain.model.common.RelatedParty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

/**
 * TMF 620 ProductCatalog domain model.
 * Represents a collection of ProductOfferings intended for a specific distribution context.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductCatalog {
    private String id;
    private String href;
    private String name;
    private String description;
    private String version;
    private OffsetDateTime lastUpdate;
    private String lifecycleStatus;
    private OffsetDateTime validForStart;
    private OffsetDateTime validForEnd;
    private String catalogType;
    private List<String> categoryIds;
    private List<RelatedParty> relatedParties;
    private Map<String, Object> additionalProperties;

    // Audit fields
    private String createdBy;
    private OffsetDateTime createdAt;
    private String lastModifiedBy;
    private OffsetDateTime lastModifiedAt;
}
