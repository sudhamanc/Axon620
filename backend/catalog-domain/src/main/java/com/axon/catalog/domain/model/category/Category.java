package com.axon.catalog.domain.model.category;

import com.axon.catalog.domain.model.common.*;
import jakarta.validation.Valid;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Aggregate root representing a TMF 620 Category.
 * Categories organize product offerings into a navigable taxonomy.
 * A category can be a root category or a sub-category of another.
 *
 * <p>Semantic metadata: Provides hierarchical navigation structure for the catalog.
 * MCP/AI agents traverse the category tree to discover offerings by domain,
 * enabling faceted search and contextual recommendations.</p>
 */
public class Category extends BaseEntity {

    /** Indicates whether this is a root-level category (no parent). */
    private boolean isRoot;

    /** Reference to the parent category, null if root. */
    private EntityId parentId;

    /** Sub-category references. */
    private List<EntityId> subCategoryIds;

    /** Product offering references within this category. */
    private List<EntityId> productOfferingIds;

    private Category() {
        super();
        this.isRoot = true;
        this.subCategoryIds = new ArrayList<>();
        this.productOfferingIds = new ArrayList<>();
        setAtType("Category");
    }

    public static Builder builder() {
        return new Builder();
    }

    // --- Getters ---

    public boolean isRoot() {
        return isRoot;
    }

    public EntityId getParentId() {
        return parentId;
    }

    public List<EntityId> getSubCategoryIds() {
        return Collections.unmodifiableList(subCategoryIds);
    }

    public List<EntityId> getProductOfferingIds() {
        return Collections.unmodifiableList(productOfferingIds);
    }

    // --- Domain operations ---

    public void addSubCategory(EntityId subCategoryId) {
        if (!subCategoryIds.contains(subCategoryId)) {
            subCategoryIds.add(subCategoryId);
            touch();
        }
    }

    public void removeSubCategory(EntityId subCategoryId) {
        if (subCategoryIds.remove(subCategoryId)) {
            touch();
        }
    }

    public void addProductOffering(EntityId offeringId) {
        if (!productOfferingIds.contains(offeringId)) {
            productOfferingIds.add(offeringId);
            touch();
        }
    }

    public void removeProductOffering(EntityId offeringId) {
        if (productOfferingIds.remove(offeringId)) {
            touch();
        }
    }

    public void assignParent(EntityId parentId) {
        this.parentId = parentId;
        this.isRoot = (parentId == null);
        touch();
    }

    // --- Builder ---

    public static final class Builder {
        private final Category instance = new Category();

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

        public Builder isRoot(boolean isRoot) {
            instance.isRoot = isRoot;
            return this;
        }

        public Builder parentId(EntityId parentId) {
            instance.parentId = parentId;
            if (parentId != null) {
                instance.isRoot = false;
            }
            return this;
        }

        public Builder subCategoryIds(List<EntityId> ids) {
            instance.subCategoryIds = ids != null ? new ArrayList<>(ids) : new ArrayList<>();
            return this;
        }

        public Builder productOfferingIds(List<EntityId> ids) {
            instance.productOfferingIds = ids != null ? new ArrayList<>(ids) : new ArrayList<>();
            return this;
        }

        public Category build() {
            return instance;
        }
    }
}
