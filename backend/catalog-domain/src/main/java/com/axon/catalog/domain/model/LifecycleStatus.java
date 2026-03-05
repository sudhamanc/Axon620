package com.axon.catalog.domain.model;

import java.util.Map;
import java.util.Set;

/**
 * TMF 620 lifecycle status enumeration with valid state transitions.
 * Implements the TMF lifecycle state machine for catalog entities.
 */
public enum LifecycleStatus {
    IN_STUDY("In study"),
    IN_DESIGN("In design"),
    IN_TEST("In test"),
    ACTIVE("Active"),
    LAUNCHED("Launched"),
    RETIRED("Retired"),
    OBSOLETE("Obsolete");

    private final String tmfValue;

    private static final Map<LifecycleStatus, Set<LifecycleStatus>> VALID_TRANSITIONS = Map.of(
            IN_STUDY, Set.of(IN_DESIGN, RETIRED),
            IN_DESIGN, Set.of(IN_TEST, IN_STUDY, RETIRED),
            IN_TEST, Set.of(ACTIVE, IN_DESIGN, RETIRED),
            ACTIVE, Set.of(LAUNCHED, RETIRED),
            LAUNCHED, Set.of(ACTIVE, RETIRED),
            RETIRED, Set.of(OBSOLETE),
            OBSOLETE, Set.of()
    );

    LifecycleStatus(String tmfValue) {
        this.tmfValue = tmfValue;
    }

    public String getTmfValue() {
        return tmfValue;
    }

    public boolean canTransitionTo(LifecycleStatus target) {
        return VALID_TRANSITIONS.getOrDefault(this, Set.of()).contains(target);
    }

    public static LifecycleStatus fromTmfValue(String tmfValue) {
        for (LifecycleStatus status : values()) {
            if (status.tmfValue.equalsIgnoreCase(tmfValue)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown TMF lifecycle status: " + tmfValue);
    }
}
