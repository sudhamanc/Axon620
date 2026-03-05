package com.axon.catalog.domain.model.common;

import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.util.Objects;

/**
 * Value object representing a reference to a constraint.
 *
 * <p>Semantic metadata: References business rules or policy constraints applied
 * to offerings and prices. MCP/AI agents can resolve these to evaluate
 * eligibility and compatibility rules.</p>
 */
public final class ConstraintRef implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "Constraint reference ID must not be null")
    private final String id;
    private final String href;
    private final String name;
    private final String version;

    private ConstraintRef(String id, String href, String name, String version) {
        this.id = Objects.requireNonNull(id, "Constraint reference ID must not be null");
        this.href = href;
        this.name = name;
        this.version = version;
    }

    public static ConstraintRef of(String id, String name) {
        return new ConstraintRef(id, null, name, null);
    }

    public static ConstraintRef of(String id, String href, String name, String version) {
        return new ConstraintRef(id, href, name, version);
    }

    public String getId() { return id; }
    public String getHref() { return href; }
    public String getName() { return name; }
    public String getVersion() { return version; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ConstraintRef that = (ConstraintRef) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() { return id.hashCode(); }

    @Override
    public String toString() {
        return "ConstraintRef{id='" + id + "', name='" + name + "'}";
    }
}
