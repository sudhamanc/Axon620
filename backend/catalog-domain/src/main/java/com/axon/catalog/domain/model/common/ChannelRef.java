package com.axon.catalog.domain.model.common;

import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.util.Objects;

/**
 * Value object representing a reference to a sales or distribution channel.
 *
 * <p>Semantic metadata: Links offerings to distribution channels (e.g., web, retail, partner).
 * MCP/AI agents can filter offerings by channel availability.</p>
 */
public final class ChannelRef implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "Channel reference ID must not be null")
    private final String id;
    private final String href;
    private final String name;

    private ChannelRef(String id, String href, String name) {
        this.id = Objects.requireNonNull(id, "Channel reference ID must not be null");
        this.href = href;
        this.name = name;
    }

    public static ChannelRef of(String id, String name) {
        return new ChannelRef(id, null, name);
    }

    public static ChannelRef of(String id, String href, String name) {
        return new ChannelRef(id, href, name);
    }

    public String getId() { return id; }
    public String getHref() { return href; }
    public String getName() { return name; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChannelRef that = (ChannelRef) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() { return id.hashCode(); }

    @Override
    public String toString() {
        return "ChannelRef{id='" + id + "', name='" + name + "'}";
    }
}
