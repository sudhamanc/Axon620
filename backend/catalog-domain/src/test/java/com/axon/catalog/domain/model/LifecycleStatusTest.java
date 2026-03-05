package com.axon.catalog.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("LifecycleStatus enum (com.axon.catalog.domain.model)")
class LifecycleStatusTest {

    @Nested
    @DisplayName("canTransitionTo")
    class CanTransitionTo {

        @ParameterizedTest(name = "{0} -> {1} should be allowed")
        @CsvSource({
                "IN_STUDY, IN_DESIGN",
                "IN_STUDY, RETIRED",
                "IN_DESIGN, IN_TEST",
                "IN_DESIGN, IN_STUDY",
                "IN_DESIGN, RETIRED",
                "IN_TEST, ACTIVE",
                "IN_TEST, IN_DESIGN",
                "IN_TEST, RETIRED",
                "ACTIVE, LAUNCHED",
                "ACTIVE, RETIRED",
                "LAUNCHED, ACTIVE",
                "LAUNCHED, RETIRED",
                "RETIRED, OBSOLETE"
        })
        void shouldAllowValidTransitions(LifecycleStatus from, LifecycleStatus to) {
            assertThat(from.canTransitionTo(to)).isTrue();
        }

        @ParameterizedTest(name = "{0} -> {1} should be rejected")
        @CsvSource({
                "IN_STUDY, ACTIVE",
                "IN_STUDY, LAUNCHED",
                "IN_STUDY, OBSOLETE",
                "IN_STUDY, IN_TEST",
                "ACTIVE, IN_STUDY",
                "ACTIVE, IN_DESIGN",
                "ACTIVE, IN_TEST",
                "ACTIVE, OBSOLETE",
                "OBSOLETE, ACTIVE",
                "OBSOLETE, RETIRED",
                "OBSOLETE, IN_STUDY"
        })
        void shouldRejectInvalidTransitions(LifecycleStatus from, LifecycleStatus to) {
            assertThat(from.canTransitionTo(to)).isFalse();
        }

        @Test
        @DisplayName("OBSOLETE is terminal with no allowed transitions")
        void obsoleteIsTerminal() {
            for (LifecycleStatus target : LifecycleStatus.values()) {
                assertThat(LifecycleStatus.OBSOLETE.canTransitionTo(target))
                        .as("OBSOLETE -> %s", target)
                        .isFalse();
            }
        }

        @Test
        @DisplayName("self-transitions should not be allowed")
        void selfTransitionsNotAllowed() {
            for (LifecycleStatus status : LifecycleStatus.values()) {
                assertThat(status.canTransitionTo(status))
                        .as("Self-transition for %s", status)
                        .isFalse();
            }
        }
    }

    @Nested
    @DisplayName("getTmfValue")
    class GetTmfValue {

        @ParameterizedTest
        @CsvSource({
                "IN_STUDY, In study",
                "IN_DESIGN, In design",
                "IN_TEST, In test",
                "ACTIVE, Active",
                "LAUNCHED, Launched",
                "RETIRED, Retired",
                "OBSOLETE, Obsolete"
        })
        @DisplayName("should return correct TMF display value")
        void shouldReturnCorrectTmfValue(LifecycleStatus status, String expected) {
            assertThat(status.getTmfValue()).isEqualTo(expected);
        }
    }

    @Nested
    @DisplayName("fromTmfValue")
    class FromTmfValue {

        @ParameterizedTest
        @CsvSource({
                "In study, IN_STUDY",
                "In design, IN_DESIGN",
                "In test, IN_TEST",
                "Active, ACTIVE",
                "Launched, LAUNCHED",
                "Retired, RETIRED",
                "Obsolete, OBSOLETE"
        })
        @DisplayName("should parse TMF display name to enum")
        void shouldParseTmfValue(String tmfValue, LifecycleStatus expected) {
            assertThat(LifecycleStatus.fromTmfValue(tmfValue)).isEqualTo(expected);
        }

        @Test
        @DisplayName("should be case-insensitive")
        void shouldBeCaseInsensitive() {
            assertThat(LifecycleStatus.fromTmfValue("in study")).isEqualTo(LifecycleStatus.IN_STUDY);
            assertThat(LifecycleStatus.fromTmfValue("IN STUDY")).isEqualTo(LifecycleStatus.IN_STUDY);
            assertThat(LifecycleStatus.fromTmfValue("active")).isEqualTo(LifecycleStatus.ACTIVE);
            assertThat(LifecycleStatus.fromTmfValue("ACTIVE")).isEqualTo(LifecycleStatus.ACTIVE);
        }

        @Test
        @DisplayName("should throw IllegalArgumentException for unknown value")
        void shouldThrowForUnknownValue() {
            assertThatThrownBy(() -> LifecycleStatus.fromTmfValue("Unknown"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Unknown TMF lifecycle status");
        }

        @ParameterizedTest
        @ValueSource(strings = {"", "   ", "Draft", "Pending", "IN_STUDY"})
        @DisplayName("should throw for invalid TMF values")
        void shouldThrowForInvalidValues(String invalidValue) {
            assertThatThrownBy(() -> LifecycleStatus.fromTmfValue(invalidValue))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Test
    @DisplayName("all enum values should have non-null TMF values")
    void allValuesHaveTmfValue() {
        for (LifecycleStatus status : LifecycleStatus.values()) {
            assertThat(status.getTmfValue()).isNotNull().isNotBlank();
        }
    }

    @Test
    @DisplayName("round-trip: getTmfValue -> fromTmfValue should return same enum")
    void roundTrip() {
        for (LifecycleStatus status : LifecycleStatus.values()) {
            assertThat(LifecycleStatus.fromTmfValue(status.getTmfValue())).isEqualTo(status);
        }
    }
}
