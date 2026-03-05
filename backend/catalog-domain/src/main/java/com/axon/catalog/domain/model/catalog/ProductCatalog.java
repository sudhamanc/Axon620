package com.axon.catalog.domain.model.catalog;

import com.axon.catalog.domain.model.common.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Aggregate root representing a TMF 620 Product Catalog.
 * A catalog is a collection of product offerings organized into categories,
 * made available through one or more channels for a defined time period.
 *
 * <p>Semantic metadata: The top-level container for all product catalog content.
 * MCP/AI agents use catalogs as entry points for product discovery, navigating
 * through category hierarchies and offering relationships.</p>
 */
public class ProductCatalog extends BaseEntity {

    @Valid
    private List<RelatedParty> relatedParty;

    /** References to root categories within this catalog. */
    private List<EntityId> categoryIds;

    private ProductCatalog() {
        super();
        this.relatedParty = new ArrayList<>();
        this.categoryIds = new ArrayList<>();
        setAtType("ProductCatalog");
    }

    public static Builder builder() {
        return new Builder();
    }

    // --- Getters ---

    public List<RelatedParty> getRelatedParty() {
        return Collections.unmodifiableList(relatedParty);
    }

    public List<EntityId> getCategoryIds() {
        return Collections.unmodifiableList(categoryIds);
    }

    // --- Domain operations ---

    public void addCategory(EntityId categoryId) {
        if (!categoryIds.contains(categoryId)) {
            categoryIds.add(categoryId);
            touch();
        }
    }

    public void removeCategory(EntityId categoryId) {
        if (categoryIds.remove(categoryId)) {
            touch();
        }
    }

    public void addRelatedParty(RelatedParty party) {
        relatedParty.add(party);
        touch();
    }

    // --- Builder ---

    public static final class Builder {
        private final ProductCatalog instance = new ProductCatalog();

        private Builder() {}

        public Builder id(EntityId id) { instance.setId(id); return this; }
        public Builder href(String href) { instance.setHref(href); return this; }
        public Builder name(String name) { instance.setName(name); return this; }
        public Builder description(String description) { instance.setDescription(description); return this; }
        public Builder version(String version) { instance.setVersion(version); return this; }
        public Builder lifecycleStatus(LifecycleStatus status) { instance.setLifecycleStatus(status); return this; }
        public Builder validFor(TimePeriod validFor) { instance.setValidFor(validFor); return this; }
        public Builder lastUpdate(OffsetDateTime lastUpdate) { instance.setLastUpdate(lastUpdate); return this; }
        public Builder createdAt(OffsetDateTime createdAt) { instance.setCreatedAt(createdAt); return this; }
        public Builder atType(String atType) { instance.setAtType(atType); return this; }
        public Builder atBaseType(String atBaseType) { instance.setAtBaseType(atBaseType); return this; }
        public Builder atSchemaLocation(String atSchemaLocation) { instance.setAtSchemaLocation(atSchemaLocation); return this; }
        public Builder extendedParameters(Map<String, Object> params) { instance.setExtendedParameters(params); return this; }

        public Builder relatedParty(List<RelatedParty> parties) {
            instance.relatedParty = parties != null ? new ArrayList<>(parties) : new ArrayList<>();
            return this;
        }

        public Builder categoryIds(List<EntityId> ids) {
            instance.categoryIds = ids != null ? new ArrayList<>(ids) : new ArrayList<>();
            return this;
        }

        public ProductCatalog build() {
            return instance;
        }
    }
}
