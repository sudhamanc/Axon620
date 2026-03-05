package com.axon.catalog.domain.model.common;

import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.util.Objects;

/**
 * Value object representing a reference to a service level agreement.
 *
 * <p>Semantic metadata: Links product offerings to SLA guarantees.
 * MCP/AI agents can resolve these to compare service quality commitments
 * across competing offerings.</p>
 */
public final class ServiceLevelAgreementRef implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "SLA reference ID must not be null")
    private final String id;
    private final String href;
    private final String name;

    private ServiceLevelAgreementRef(String id, String href, String name) {
        this.id = Objects.requireNonNull(id, "SLA reference ID must not be null");
        this.href = href;
        this.name = name;
    }

    public static ServiceLevelAgreementRef of(String id, String name) {
        return new ServiceLevelAgreementRef(id, null, name);
    }

    public static ServiceLevelAgreementRef of(String id, String href, String name) {
        return new ServiceLevelAgreementRef(id, href, name);
    }

    public String getId() { return id; }
    public String getHref() { return href; }
    public String getName() { return name; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ServiceLevelAgreementRef that = (ServiceLevelAgreementRef) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() { return id.hashCode(); }

    @Override
    public String toString() {
        return "ServiceLevelAgreementRef{id='" + id + "', name='" + name + "'}";
    }
}
