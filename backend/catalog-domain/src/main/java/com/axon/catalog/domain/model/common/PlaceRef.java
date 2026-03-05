package com.axon.catalog.domain.model.common;

import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.util.Objects;

/**
 * Value object representing a reference to a geographic place or location.
 *
 * <p>Semantic metadata: Links offerings and prices to geographic availability.
 * MCP/AI agents can use this for location-based offering discovery and
 * regional pricing resolution.</p>
 */
public final class PlaceRef implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "Place reference ID must not be null")
    private final String id;
    private final String href;
    private final String name;

    private PlaceRef(String id, String href, String name) {
        this.id = Objects.requireNonNull(id, "Place reference ID must not be null");
        this.href = href;
        this.name = name;
    }

    public static PlaceRef of(String id, String name) {
        return new PlaceRef(id, null, name);
    }

    public static PlaceRef of(String id, String href, String name) {
        return new PlaceRef(id, href, name);
    }

    public String getId() { return id; }
    public String getHref() { return href; }
    public String getName() { return name; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PlaceRef that = (PlaceRef) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() { return id.hashCode(); }

    @Override
    public String toString() {
        return "PlaceRef{id='" + id + "', name='" + name + "'}";
    }
}
