package com.axon.catalog.domain.model.common;

/**
 * Enumeration of TMF 620 lifecycle statuses for catalog entities.
 *
 * <p>Semantic metadata: Represents the TMF product lifecycle state machine.
 * MCP/AI agents can use this to determine entity availability, filter
 * actionable items, and enforce governance workflows.</p>
 */
public enum LifecycleStatus {

    /** Entity is being studied for feasibility. */
    IN_STUDY("In study"),

    /** Entity is being designed. */
    IN_DESIGN("In design"),

    /** Entity is undergoing testing. */
    IN_TEST("In test"),

    /** Entity is active and available for use internally. */
    ACTIVE("Active"),

    /** Entity is launched and externally available. */
    LAUNCHED("Launched"),

    /** Entity has been retired from active use. */
    RETIRED("Retired"),

    /** Entity is obsolete and should no longer be referenced. */
    OBSOLETE("Obsolete"),

    /** Entity was rejected during review. */
    REJECTED("Rejected");

    private final String displayName;

    LifecycleStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns true if this status represents a commercially available state.
     */
    public boolean isAvailable() {
        return this == ACTIVE || this == LAUNCHED;
    }

    /**
     * Returns true if this status represents a terminal state.
     */
    public boolean isTerminal() {
        return this == RETIRED || this == OBSOLETE || this == REJECTED;
    }

    /**
     * Returns true if this status represents a draft/development state.
     */
    public boolean isDraft() {
        return this == IN_STUDY || this == IN_DESIGN || this == IN_TEST;
    }
}
