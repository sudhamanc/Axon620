package com.axon.catalog.domain.model.specification;

import jakarta.validation.constraints.NotBlank;

import java.io.Serializable;
import java.util.Objects;

/**
 * Value object representing the target product schema reference.
 * Defines the JSON Schema that a product instance must conform to.
 *
 * <p>Semantic metadata: Enables MCP/AI agents to discover and validate
 * the structure of product instances created from a specification.</p>
 */
public final class TargetProductSchema implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "Target product schema @type must not be blank")
    private final String atType;

    @NotBlank(message = "Target product schema @schemaLocation must not be blank")
    private final String atSchemaLocation;

    private TargetProductSchema(String atType, String atSchemaLocation) {
        this.atType = Objects.requireNonNull(atType, "@type must not be null");
        this.atSchemaLocation = Objects.requireNonNull(atSchemaLocation, "@schemaLocation must not be null");
    }

    public static TargetProductSchema of(String atType, String atSchemaLocation) {
        return new TargetProductSchema(atType, atSchemaLocation);
    }

    public String getAtType() {
        return atType;
    }

    public String getAtSchemaLocation() {
        return atSchemaLocation;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TargetProductSchema that = (TargetProductSchema) o;
        return atType.equals(that.atType) && atSchemaLocation.equals(that.atSchemaLocation);
    }

    @Override
    public int hashCode() {
        return Objects.hash(atType, atSchemaLocation);
    }

    @Override
    public String toString() {
        return "TargetProductSchema{@type='" + atType + "', @schemaLocation='" + atSchemaLocation + "'}";
    }
}
