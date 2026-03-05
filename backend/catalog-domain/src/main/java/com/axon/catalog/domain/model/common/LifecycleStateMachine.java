package com.axon.catalog.domain.model.common;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Validates lifecycle state transitions for TMF 620 catalog entities.
 * Enforces the allowed transition graph to prevent invalid state changes.
 *
 * <p>Semantic metadata: Encodes the TMF 620 lifecycle governance rules.
 * MCP/AI agents can query allowed transitions to present valid next-actions
 * and enforce workflow compliance.</p>
 *
 * <p>Transition graph:
 * <pre>
 *   IN_STUDY  -> IN_DESIGN, REJECTED
 *   IN_DESIGN -> IN_TEST, IN_STUDY, REJECTED
 *   IN_TEST   -> ACTIVE, IN_DESIGN, REJECTED
 *   ACTIVE    -> LAUNCHED, RETIRED
 *   LAUNCHED  -> RETIRED
 *   RETIRED   -> OBSOLETE, LAUNCHED
 *   OBSOLETE  -> (terminal)
 *   REJECTED  -> (terminal)
 * </pre>
 * </p>
 */
public final class LifecycleStateMachine {

    private static final Map<LifecycleStatus, Set<LifecycleStatus>> TRANSITIONS;

    static {
        Map<LifecycleStatus, Set<LifecycleStatus>> map = new EnumMap<>(LifecycleStatus.class);

        map.put(LifecycleStatus.IN_STUDY,
                EnumSet.of(LifecycleStatus.IN_DESIGN, LifecycleStatus.REJECTED));
        map.put(LifecycleStatus.IN_DESIGN,
                EnumSet.of(LifecycleStatus.IN_TEST, LifecycleStatus.IN_STUDY, LifecycleStatus.REJECTED));
        map.put(LifecycleStatus.IN_TEST,
                EnumSet.of(LifecycleStatus.ACTIVE, LifecycleStatus.IN_DESIGN, LifecycleStatus.REJECTED));
        map.put(LifecycleStatus.ACTIVE,
                EnumSet.of(LifecycleStatus.LAUNCHED, LifecycleStatus.RETIRED));
        map.put(LifecycleStatus.LAUNCHED,
                EnumSet.of(LifecycleStatus.RETIRED));
        map.put(LifecycleStatus.RETIRED,
                EnumSet.of(LifecycleStatus.OBSOLETE, LifecycleStatus.LAUNCHED));
        map.put(LifecycleStatus.OBSOLETE,
                EnumSet.noneOf(LifecycleStatus.class));
        map.put(LifecycleStatus.REJECTED,
                EnumSet.noneOf(LifecycleStatus.class));

        TRANSITIONS = Collections.unmodifiableMap(map);
    }

    private LifecycleStateMachine() {
        // Utility class
    }

    /**
     * Returns true if transitioning from {@code current} to {@code target} is allowed.
     */
    public static boolean isTransitionAllowed(LifecycleStatus current, LifecycleStatus target) {
        if (current == null || target == null) {
            return false;
        }
        Set<LifecycleStatus> allowed = TRANSITIONS.get(current);
        return allowed != null && allowed.contains(target);
    }

    /**
     * Validates a transition, throwing an exception if it is not allowed.
     *
     * @throws IllegalStateException if the transition is invalid
     */
    public static void validateTransition(LifecycleStatus current, LifecycleStatus target) {
        if (!isTransitionAllowed(current, target)) {
            throw new IllegalStateException(
                    "Invalid lifecycle transition from " + current + " to " + target
                            + ". Allowed transitions from " + current + ": " + getAllowedTransitions(current));
        }
    }

    /**
     * Returns the set of statuses that can be reached from the given status.
     */
    public static Set<LifecycleStatus> getAllowedTransitions(LifecycleStatus current) {
        if (current == null) {
            return Collections.emptySet();
        }
        Set<LifecycleStatus> allowed = TRANSITIONS.get(current);
        return allowed != null ? Collections.unmodifiableSet(allowed) : Collections.emptySet();
    }
}
