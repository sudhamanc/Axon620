package com.axon.catalog.domain.model.common;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.util.Objects;

/**
 * Value object representing a reference to a related party (individual or organization).
 *
 * <p>Semantic metadata: Links catalog entities to party/role management domains.
 * MCP/AI agents can resolve party references to determine ownership, accountability,
 * and authorization for catalog operations.</p>
 */
public final class RelatedParty implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "Related party ID must not be null")
    private final String id;

    private final String href;

    @NotBlank(message = "Related party name must not be blank")
    private final String name;

    @NotBlank(message = "Related party role must not be blank")
    private final String role;

    /** TMF @referredType discriminator for the party type. */
    private final String atReferredType;

    private RelatedParty(Builder builder) {
        this.id = Objects.requireNonNull(builder.id, "Related party ID must not be null");
        this.name = builder.name;
        this.role = builder.role;
        this.href = builder.href;
        this.atReferredType = builder.atReferredType;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getId() {
        return id;
    }

    public String getHref() {
        return href;
    }

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }

    public String getAtReferredType() {
        return atReferredType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RelatedParty that = (RelatedParty) o;
        return id.equals(that.id) && Objects.equals(role, that.role);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, role);
    }

    @Override
    public String toString() {
        return "RelatedParty{id='" + id + "', name='" + name + "', role='" + role + "'}";
    }

    public static final class Builder {
        private String id;
        private String href;
        private String name;
        private String role;
        private String atReferredType;

        private Builder() {}

        public Builder id(String id) { this.id = id; return this; }
        public Builder href(String href) { this.href = href; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder role(String role) { this.role = role; return this; }
        public Builder atReferredType(String atReferredType) { this.atReferredType = atReferredType; return this; }

        public RelatedParty build() {
            return new RelatedParty(this);
        }
    }
}
