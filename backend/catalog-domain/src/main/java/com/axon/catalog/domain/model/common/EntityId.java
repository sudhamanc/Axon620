package com.axon.catalog.domain.model.common;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * Value object representing a UUID-based entity identifier.
 * Immutable and suitable for use as a map key or in collections.
 *
 * <p>Semantic metadata: This value object uniquely identifies any TMF 620 domain entity
 * and can be used by MCP/AI agents to resolve cross-references between catalog resources.</p>
 */
public final class EntityId implements Serializable, Comparable<EntityId> {

    private static final long serialVersionUID = 1L;

    private final UUID value;

    private EntityId(UUID value) {
        this.value = Objects.requireNonNull(value, "Entity ID value must not be null");
    }

    /**
     * Creates a new EntityId wrapping the given UUID.
     */
    public static EntityId of(UUID value) {
        return new EntityId(value);
    }

    /**
     * Creates a new EntityId by parsing a UUID string.
     */
    public static EntityId of(String value) {
        Objects.requireNonNull(value, "Entity ID string must not be null");
        return new EntityId(UUID.fromString(value));
    }

    /**
     * Generates a new random EntityId.
     */
    public static EntityId generate() {
        return new EntityId(UUID.randomUUID());
    }

    public UUID value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EntityId entityId = (EntityId) o;
        return value.equals(entityId.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value.toString();
    }

    @Override
    public int compareTo(EntityId other) {
        return this.value.compareTo(other.value);
    }
}
