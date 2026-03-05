package com.axon.catalog.domain.model.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatNoException;

@DisplayName("LifecycleStateMachine")
class LifecycleStateMachineTest {

    @Nested
    @DisplayName("isTransitionAllowed")
    class IsTransitionAllowed {

        @ParameterizedTest(name = "{0} -> {1} should be allowed")
        @MethodSource("com.axon.catalog.domain.model.common.LifecycleStateMachineTest#validTransitions")
        void shouldAllowValidTransitions(LifecycleStatus from, LifecycleStatus to) {
            assertThat(LifecycleStateMachine.isTransitionAllowed(from, to)).isTrue();
        }

        @ParameterizedTest(name = "{0} -> {1} should be rejected")
        @MethodSource("com.axon.catalog.domain.model.common.LifecycleStateMachineTest#invalidTransitions")
        void shouldRejectInvalidTransitions(LifecycleStatus from, LifecycleStatus to) {
            assertThat(LifecycleStateMachine.isTransitionAllowed(from, to)).isFalse();
        }

        @Test
        @DisplayName("should return false when current is null")
        void shouldReturnFalseWhenCurrentIsNull() {
            assertThat(LifecycleStateMachine.isTransitionAllowed(null, LifecycleStatus.ACTIVE)).isFalse();
        }

        @Test
        @DisplayName("should return false when target is null")
        void shouldReturnFalseWhenTargetIsNull() {
            assertThat(LifecycleStateMachine.isTransitionAllowed(LifecycleStatus.IN_STUDY, null)).isFalse();
        }

        @Test
        @DisplayName("should return false when both are null")
        void shouldReturnFalseWhenBothNull() {
            assertThat(LifecycleStateMachine.isTransitionAllowed(null, null)).isFalse();
        }

        @Test
        @DisplayName("should not allow self-transition")
        void shouldNotAllowSelfTransition() {
            for (LifecycleStatus status : LifecycleStatus.values()) {
                assertThat(LifecycleStateMachine.isTransitionAllowed(status, status))
                        .as("Self-transition for %s", status)
                        .isFalse();
            }
        }
    }

    @Nested
    @DisplayName("validateTransition")
    class ValidateTransition {

        @ParameterizedTest(name = "{0} -> {1} should not throw")
        @MethodSource("com.axon.catalog.domain.model.common.LifecycleStateMachineTest#validTransitions")
        void shouldNotThrowForValidTransitions(LifecycleStatus from, LifecycleStatus to) {
            assertThatNoException().isThrownBy(() ->
                    LifecycleStateMachine.validateTransition(from, to));
        }

        @Test
        @DisplayName("should throw IllegalStateException for invalid transition")
        void shouldThrowForInvalidTransition() {
            assertThatThrownBy(() ->
                    LifecycleStateMachine.validateTransition(LifecycleStatus.IN_STUDY, LifecycleStatus.ACTIVE))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Invalid lifecycle transition")
                    .hasMessageContaining("IN_STUDY")
                    .hasMessageContaining("ACTIVE");
        }

        @Test
        @DisplayName("should throw for transition from terminal OBSOLETE")
        void shouldThrowForTransitionFromObsolete() {
            assertThatThrownBy(() ->
                    LifecycleStateMachine.validateTransition(LifecycleStatus.OBSOLETE, LifecycleStatus.ACTIVE))
                    .isInstanceOf(IllegalStateException.class);
        }

        @Test
        @DisplayName("should throw for transition from terminal REJECTED")
        void shouldThrowForTransitionFromRejected() {
            assertThatThrownBy(() ->
                    LifecycleStateMachine.validateTransition(LifecycleStatus.REJECTED, LifecycleStatus.IN_STUDY))
                    .isInstanceOf(IllegalStateException.class);
        }

        @Test
        @DisplayName("should throw when current is null")
        void shouldThrowWhenCurrentIsNull() {
            assertThatThrownBy(() ->
                    LifecycleStateMachine.validateTransition(null, LifecycleStatus.ACTIVE))
                    .isInstanceOf(IllegalStateException.class);
        }
    }

    @Nested
    @DisplayName("getAllowedTransitions")
    class GetAllowedTransitions {

        @Test
        @DisplayName("IN_STUDY can transition to IN_DESIGN and REJECTED")
        void inStudyTransitions() {
            assertThat(LifecycleStateMachine.getAllowedTransitions(LifecycleStatus.IN_STUDY))
                    .containsExactlyInAnyOrder(LifecycleStatus.IN_DESIGN, LifecycleStatus.REJECTED);
        }

        @Test
        @DisplayName("IN_DESIGN can transition to IN_TEST, IN_STUDY, and REJECTED")
        void inDesignTransitions() {
            assertThat(LifecycleStateMachine.getAllowedTransitions(LifecycleStatus.IN_DESIGN))
                    .containsExactlyInAnyOrder(LifecycleStatus.IN_TEST, LifecycleStatus.IN_STUDY, LifecycleStatus.REJECTED);
        }

        @Test
        @DisplayName("IN_TEST can transition to ACTIVE, IN_DESIGN, and REJECTED")
        void inTestTransitions() {
            assertThat(LifecycleStateMachine.getAllowedTransitions(LifecycleStatus.IN_TEST))
                    .containsExactlyInAnyOrder(LifecycleStatus.ACTIVE, LifecycleStatus.IN_DESIGN, LifecycleStatus.REJECTED);
        }

        @Test
        @DisplayName("ACTIVE can transition to LAUNCHED and RETIRED")
        void activeTransitions() {
            assertThat(LifecycleStateMachine.getAllowedTransitions(LifecycleStatus.ACTIVE))
                    .containsExactlyInAnyOrder(LifecycleStatus.LAUNCHED, LifecycleStatus.RETIRED);
        }

        @Test
        @DisplayName("LAUNCHED can transition to RETIRED")
        void launchedTransitions() {
            assertThat(LifecycleStateMachine.getAllowedTransitions(LifecycleStatus.LAUNCHED))
                    .containsExactlyInAnyOrder(LifecycleStatus.RETIRED);
        }

        @Test
        @DisplayName("RETIRED can transition to OBSOLETE and LAUNCHED")
        void retiredTransitions() {
            assertThat(LifecycleStateMachine.getAllowedTransitions(LifecycleStatus.RETIRED))
                    .containsExactlyInAnyOrder(LifecycleStatus.OBSOLETE, LifecycleStatus.LAUNCHED);
        }

        @Test
        @DisplayName("OBSOLETE is terminal with no transitions")
        void obsoleteIsTerminal() {
            assertThat(LifecycleStateMachine.getAllowedTransitions(LifecycleStatus.OBSOLETE)).isEmpty();
        }

        @Test
        @DisplayName("REJECTED is terminal with no transitions")
        void rejectedIsTerminal() {
            assertThat(LifecycleStateMachine.getAllowedTransitions(LifecycleStatus.REJECTED)).isEmpty();
        }

        @Test
        @DisplayName("should return empty set for null input")
        void shouldReturnEmptySetForNull() {
            assertThat(LifecycleStateMachine.getAllowedTransitions(null)).isEmpty();
        }

        @ParameterizedTest
        @EnumSource(LifecycleStatus.class)
        @DisplayName("returned set should be unmodifiable")
        void returnedSetShouldBeUnmodifiable(LifecycleStatus status) {
            Set<LifecycleStatus> transitions = LifecycleStateMachine.getAllowedTransitions(status);
            assertThatThrownBy(() -> transitions.add(LifecycleStatus.ACTIVE))
                    .isInstanceOf(UnsupportedOperationException.class);
        }
    }

    // --- Test data providers ---

    static Stream<Arguments> validTransitions() {
        return Stream.of(
                // IN_STUDY transitions
                Arguments.of(LifecycleStatus.IN_STUDY, LifecycleStatus.IN_DESIGN),
                Arguments.of(LifecycleStatus.IN_STUDY, LifecycleStatus.REJECTED),
                // IN_DESIGN transitions
                Arguments.of(LifecycleStatus.IN_DESIGN, LifecycleStatus.IN_TEST),
                Arguments.of(LifecycleStatus.IN_DESIGN, LifecycleStatus.IN_STUDY),
                Arguments.of(LifecycleStatus.IN_DESIGN, LifecycleStatus.REJECTED),
                // IN_TEST transitions
                Arguments.of(LifecycleStatus.IN_TEST, LifecycleStatus.ACTIVE),
                Arguments.of(LifecycleStatus.IN_TEST, LifecycleStatus.IN_DESIGN),
                Arguments.of(LifecycleStatus.IN_TEST, LifecycleStatus.REJECTED),
                // ACTIVE transitions
                Arguments.of(LifecycleStatus.ACTIVE, LifecycleStatus.LAUNCHED),
                Arguments.of(LifecycleStatus.ACTIVE, LifecycleStatus.RETIRED),
                // LAUNCHED transitions
                Arguments.of(LifecycleStatus.LAUNCHED, LifecycleStatus.RETIRED),
                // RETIRED transitions
                Arguments.of(LifecycleStatus.RETIRED, LifecycleStatus.OBSOLETE),
                Arguments.of(LifecycleStatus.RETIRED, LifecycleStatus.LAUNCHED)
        );
    }

    static Stream<Arguments> invalidTransitions() {
        return Stream.of(
                // Skip forward illegally
                Arguments.of(LifecycleStatus.IN_STUDY, LifecycleStatus.ACTIVE),
                Arguments.of(LifecycleStatus.IN_STUDY, LifecycleStatus.LAUNCHED),
                Arguments.of(LifecycleStatus.IN_STUDY, LifecycleStatus.OBSOLETE),
                Arguments.of(LifecycleStatus.IN_STUDY, LifecycleStatus.IN_TEST),
                Arguments.of(LifecycleStatus.IN_STUDY, LifecycleStatus.RETIRED),
                // Go backwards illegally
                Arguments.of(LifecycleStatus.ACTIVE, LifecycleStatus.IN_STUDY),
                Arguments.of(LifecycleStatus.ACTIVE, LifecycleStatus.IN_DESIGN),
                Arguments.of(LifecycleStatus.ACTIVE, LifecycleStatus.IN_TEST),
                Arguments.of(LifecycleStatus.ACTIVE, LifecycleStatus.REJECTED),
                Arguments.of(LifecycleStatus.ACTIVE, LifecycleStatus.OBSOLETE),
                // Terminal states
                Arguments.of(LifecycleStatus.OBSOLETE, LifecycleStatus.ACTIVE),
                Arguments.of(LifecycleStatus.OBSOLETE, LifecycleStatus.RETIRED),
                Arguments.of(LifecycleStatus.REJECTED, LifecycleStatus.IN_STUDY),
                Arguments.of(LifecycleStatus.REJECTED, LifecycleStatus.IN_DESIGN),
                // LAUNCHED backwards
                Arguments.of(LifecycleStatus.LAUNCHED, LifecycleStatus.ACTIVE),
                Arguments.of(LifecycleStatus.LAUNCHED, LifecycleStatus.IN_TEST)
        );
    }
}
