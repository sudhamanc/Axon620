package com.axon.catalog.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * TMF 620 Category domain model.
 * Hierarchical classification for product offerings (e.g., Internet, Voice, Video, Bundles).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Category {
    private String id;
    private String href;
    private String name;
    private String description;
    private String version;
    private OffsetDateTime lastUpdate;
    private String lifecycleStatus;
    private OffsetDateTime validForStart;
    private OffsetDateTime validForEnd;
    private boolean isRoot;
    private String parentCategoryId;
    private List<String> subCategoryIds;
    private List<String> productOfferingIds;
    private String createdBy;
    private OffsetDateTime createdAt;
    private String lastModifiedBy;
    private OffsetDateTime lastModifiedAt;
}
