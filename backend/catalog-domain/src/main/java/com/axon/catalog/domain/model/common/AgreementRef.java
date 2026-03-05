package com.axon.catalog.domain.model.common;

import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.util.Objects;

/**
 * Value object representing a reference to an agreement.
 *
 * <p>Semantic metadata: Links product offerings to commercial agreements.
 * MCP/AI agents can resolve these to determine contractual obligations
 * and partner relationships.</p>
 */
public final class AgreementRef implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "Agreement reference ID must not be null")
    private final String id;
    private final String href;
    private final String name;

    private AgreementRef(String id, String href, String name) {
        this.id = Objects.requireNonNull(id, "Agreement reference ID must not be null");
        this.href = href;
        this.name = name;
    }

    public static AgreementRef of(String id, String name) {
        return new AgreementRef(id, null, name);
    }

    public static AgreementRef of(String id, String href, String name) {
        return new AgreementRef(id, href, name);
    }

    public String getId() { return id; }
    public String getHref() { return href; }
    public String getName() { return name; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AgreementRef that = (AgreementRef) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() { return id.hashCode(); }

    @Override
    public String toString() {
        return "AgreementRef{id='" + id + "', name='" + name + "'}";
    }
}
