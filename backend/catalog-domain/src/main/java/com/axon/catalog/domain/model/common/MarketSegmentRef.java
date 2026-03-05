package com.axon.catalog.domain.model.common;

import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.util.Objects;

/**
 * Value object representing a reference to a market segment.
 *
 * <p>Semantic metadata: Links offerings and prices to target market segments
 * (e.g., consumer, enterprise, SMB). MCP/AI agents can use this for
 * audience-targeted offering recommendations.</p>
 */
public final class MarketSegmentRef implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "Market segment reference ID must not be null")
    private final String id;
    private final String href;
    private final String name;

    private MarketSegmentRef(String id, String href, String name) {
        this.id = Objects.requireNonNull(id, "Market segment reference ID must not be null");
        this.href = href;
        this.name = name;
    }

    public static MarketSegmentRef of(String id, String name) {
        return new MarketSegmentRef(id, null, name);
    }

    public static MarketSegmentRef of(String id, String href, String name) {
        return new MarketSegmentRef(id, href, name);
    }

    public String getId() { return id; }
    public String getHref() { return href; }
    public String getName() { return name; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MarketSegmentRef that = (MarketSegmentRef) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() { return id.hashCode(); }

    @Override
    public String toString() {
        return "MarketSegmentRef{id='" + id + "', name='" + name + "'}";
    }
}
