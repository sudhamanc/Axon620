package com.axon.catalog.domain.model.common;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Abstract base class for all TMF 620 catalog domain entities.
 * Provides common fields defined by the TMF Open API standard including
 * polymorphic type discriminators and extensibility support.
 *
 * <p>Semantic metadata: The {@code atType}, {@code atBaseType}, and {@code atSchemaLocation}
 * fields enable polymorphic serialization and schema discovery. The {@code extendedParameters}
 * map supports vendor extensions and MCP/AI agent metadata enrichment without schema changes.</p>
 */
public abstract class BaseEntity {

    @NotNull(message = "Entity ID must not be null")
    private EntityId id;

    private String href;

    @NotBlank(message = "Entity name must not be blank")
    private String name;

    private String description;

    private String version;

    @NotNull(message = "Lifecycle status must not be null")
    private LifecycleStatus lifecycleStatus;

    @Valid
    private TimePeriod validFor;

    private OffsetDateTime lastUpdate;

    private OffsetDateTime createdAt;

    /** TMF polymorphic type discriminator (@type). */
    private String atType;

    /** TMF base type for polymorphic hierarchies (@baseType). */
    private String atBaseType;

    /** URI to the JSON Schema describing this entity (@schemaLocation). */
    private String atSchemaLocation;

    /**
     * Extensibility map for vendor-specific or AI-agent metadata.
     * Keys follow a namespace convention (e.g., "x-vendor-field").
     */
    private Map<String, Object> extendedParameters;

    protected BaseEntity() {
        this.id = EntityId.generate();
        this.lifecycleStatus = LifecycleStatus.IN_STUDY;
        this.createdAt = OffsetDateTime.now();
        this.lastUpdate = this.createdAt;
        this.extendedParameters = new HashMap<>();
    }

    // --- Getters ---

    public EntityId getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getVersion() {
        return version;
    }

    public LifecycleStatus getLifecycleStatus() {
        return lifecycleStatus;
    }

    public TimePeriod getValidFor() {
        return validFor;
    }

    public OffsetDateTime getLastUpdate() {
        return lastUpdate;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public String getAtType() {
        return atType;
    }

    public String getAtBaseType() {
        return atBaseType;
    }

    public String getAtSchemaLocation() {
        return atSchemaLocation;
    }

    public Map<String, Object> getExtendedParameters() {
        return Collections.unmodifiableMap(extendedParameters);
    }

    // --- Setters (protected for domain use, builder delegates) ---

    protected void setId(EntityId id) {
        this.id = Objects.requireNonNull(id, "Entity ID must not be null");
    }

    protected void setHref(String href) {
        this.href = href;
    }

    protected void setName(String name) {
        this.name = name;
    }

    protected void setDescription(String description) {
        this.description = description;
    }

    protected void setVersion(String version) {
        this.version = version;
    }

    protected void setValidFor(TimePeriod validFor) {
        this.validFor = validFor;
    }

    protected void setLastUpdate(OffsetDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }

    protected void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    protected void setAtType(String atType) {
        this.atType = atType;
    }

    protected void setAtBaseType(String atBaseType) {
        this.atBaseType = atBaseType;
    }

    protected void setAtSchemaLocation(String atSchemaLocation) {
        this.atSchemaLocation = atSchemaLocation;
    }

    protected void setExtendedParameters(Map<String, Object> extendedParameters) {
        this.extendedParameters = extendedParameters != null ? new HashMap<>(extendedParameters) : new HashMap<>();
    }

    // --- Lifecycle transition ---

    /**
     * Transitions this entity to the given lifecycle status, validating
     * the transition against the TMF lifecycle state machine.
     *
     * @throws IllegalStateException if the transition is not allowed
     */
    public void transitionTo(LifecycleStatus newStatus) {
        LifecycleStateMachine.validateTransition(this.lifecycleStatus, newStatus);
        this.lifecycleStatus = newStatus;
        this.lastUpdate = OffsetDateTime.now();
    }

    protected void setLifecycleStatus(LifecycleStatus lifecycleStatus) {
        this.lifecycleStatus = lifecycleStatus;
    }

    // --- Extended parameters convenience ---

    public void putExtendedParameter(String key, Object value) {
        this.extendedParameters.put(key, value);
        this.lastUpdate = OffsetDateTime.now();
    }

    public Object getExtendedParameter(String key) {
        return this.extendedParameters.get(key);
    }

    // --- Touch ---

    protected void touch() {
        this.lastUpdate = OffsetDateTime.now();
    }

    // --- equals / hashCode based on ID ---

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseEntity that = (BaseEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id=" + id + ", name='" + name + "', status=" + lifecycleStatus + "}";
    }
}
