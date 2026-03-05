package com.axon.catalog.domain.model.common;

import jakarta.validation.Valid;

import java.io.Serializable;
import java.util.Objects;

/**
 * Value object representing an attachment that can be either a reference or inline content.
 *
 * <p>Semantic metadata: Supports both URI-based references and inline content for
 * product images, datasheets, and specification documents. MCP/AI agents can
 * inspect mimeType and content to extract structured information from attachments.</p>
 */
public final class AttachmentRefOrValue implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String id;
    private final String href;
    private final String name;
    private final String description;
    private final String url;
    private final String mimeType;
    private final String content;
    private final Quantity size;

    @Valid
    private final TimePeriod validFor;

    private AttachmentRefOrValue(Builder builder) {
        this.id = builder.id;
        this.href = builder.href;
        this.name = builder.name;
        this.description = builder.description;
        this.url = builder.url;
        this.mimeType = builder.mimeType;
        this.content = builder.content;
        this.size = builder.size;
        this.validFor = builder.validFor;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getId() { return id; }
    public String getHref() { return href; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getUrl() { return url; }
    public String getMimeType() { return mimeType; }
    public String getContent() { return content; }
    public Quantity getSize() { return size; }
    public TimePeriod getValidFor() { return validFor; }

    /**
     * Returns true if this attachment is a reference (has URL or href) rather than inline content.
     */
    public boolean isReference() {
        return (url != null || href != null) && content == null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AttachmentRefOrValue that = (AttachmentRefOrValue) o;
        return Objects.equals(id, that.id) && Objects.equals(url, that.url);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, url);
    }

    @Override
    public String toString() {
        return "AttachmentRefOrValue{id='" + id + "', name='" + name + "', mimeType='" + mimeType + "'}";
    }

    public static final class Builder {
        private String id;
        private String href;
        private String name;
        private String description;
        private String url;
        private String mimeType;
        private String content;
        private Quantity size;
        private TimePeriod validFor;

        private Builder() {}

        public Builder id(String id) { this.id = id; return this; }
        public Builder href(String href) { this.href = href; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder url(String url) { this.url = url; return this; }
        public Builder mimeType(String mimeType) { this.mimeType = mimeType; return this; }
        public Builder content(String content) { this.content = content; return this; }
        public Builder size(Quantity size) { this.size = size; return this; }
        public Builder validFor(TimePeriod validFor) { this.validFor = validFor; return this; }

        public AttachmentRefOrValue build() {
            return new AttachmentRefOrValue(this);
        }
    }
}
