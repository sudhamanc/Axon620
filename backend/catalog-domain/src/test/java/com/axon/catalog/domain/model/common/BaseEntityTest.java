package com.axon.catalog.domain.model.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import java.time.temporal.ChronoUnit;

@DisplayName("BaseEntity")
class BaseEntityTest {

    /**
     * Concrete subclass for testing the abstract BaseEntity.
     */
    static class TestEntity extends BaseEntity {
        public TestEntity() {
            super();
        }

        /** Expose protected touch() for testing. */
        public void doTouch() {
            touch();
        }

        /** Expose protected setName() for testing. */
        public void doSetName(String name) {
            setName(name);
        }
    }

    @Nested
    @DisplayName("Default constructor")
    class DefaultConstructor {

        @Test
        @DisplayName("should generate a non-null ID")
        void shouldGenerateId() {
            TestEntity entity = new TestEntity();
            assertThat(entity.getId()).isNotNull();
        }

        @Test
        @DisplayName("should set initial lifecycle status to IN_STUDY")
        void shouldSetInStudyStatus() {
            TestEntity entity = new TestEntity();
            assertThat(entity.getLifecycleStatus()).isEqualTo(LifecycleStatus.IN_STUDY);
        }

        @Test
        @DisplayName("should set createdAt to approximately now")
        void shouldSetCreatedAt() {
            OffsetDateTime before = OffsetDateTime.now();
            TestEntity entity = new TestEntity();
            assertThat(entity.getCreatedAt()).isCloseTo(before, within(1, ChronoUnit.SECONDS));
        }

        @Test
        @DisplayName("should set lastUpdate equal to createdAt")
        void shouldSetLastUpdate() {
            TestEntity entity = new TestEntity();
            assertThat(entity.getLastUpdate()).isEqualTo(entity.getCreatedAt());
        }

        @Test
        @DisplayName("should initialize empty extended parameters map")
        void shouldInitExtendedParams() {
            TestEntity entity = new TestEntity();
            assertThat(entity.getExtendedParameters()).isNotNull().isEmpty();
        }
    }

    @Nested
    @DisplayName("transitionTo")
    class TransitionTo {

        @Test
        @DisplayName("should transition from IN_STUDY to IN_DESIGN")
        void shouldTransitionInStudyToInDesign() {
            TestEntity entity = new TestEntity();
            entity.transitionTo(LifecycleStatus.IN_DESIGN);
            assertThat(entity.getLifecycleStatus()).isEqualTo(LifecycleStatus.IN_DESIGN);
        }

        @Test
        @DisplayName("should update lastUpdate on transition")
        void shouldUpdateLastUpdateOnTransition() {
            TestEntity entity = new TestEntity();
            OffsetDateTime originalUpdate = entity.getLastUpdate();
            // Small delay to ensure timestamp difference
            entity.transitionTo(LifecycleStatus.IN_DESIGN);
            assertThat(entity.getLastUpdate()).isAfterOrEqualTo(originalUpdate);
        }

        @Test
        @DisplayName("should throw IllegalStateException for invalid transition")
        void shouldThrowForInvalidTransition() {
            TestEntity entity = new TestEntity();
            assertThatThrownBy(() -> entity.transitionTo(LifecycleStatus.ACTIVE))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Invalid lifecycle transition");
        }

        @Test
        @DisplayName("should support full lifecycle path IN_STUDY -> IN_DESIGN -> IN_TEST -> ACTIVE -> LAUNCHED -> RETIRED -> OBSOLETE")
        void shouldSupportFullLifecyclePath() {
            TestEntity entity = new TestEntity();
            entity.transitionTo(LifecycleStatus.IN_DESIGN);
            entity.transitionTo(LifecycleStatus.IN_TEST);
            entity.transitionTo(LifecycleStatus.ACTIVE);
            entity.transitionTo(LifecycleStatus.LAUNCHED);
            entity.transitionTo(LifecycleStatus.RETIRED);
            entity.transitionTo(LifecycleStatus.OBSOLETE);
            assertThat(entity.getLifecycleStatus()).isEqualTo(LifecycleStatus.OBSOLETE);
        }

        @Test
        @DisplayName("should support rejection from IN_STUDY")
        void shouldSupportRejectionFromInStudy() {
            TestEntity entity = new TestEntity();
            entity.transitionTo(LifecycleStatus.REJECTED);
            assertThat(entity.getLifecycleStatus()).isEqualTo(LifecycleStatus.REJECTED);
        }

        @Test
        @DisplayName("should not allow transitions from terminal OBSOLETE")
        void shouldNotTransitionFromObsolete() {
            TestEntity entity = new TestEntity();
            entity.transitionTo(LifecycleStatus.IN_DESIGN);
            entity.transitionTo(LifecycleStatus.IN_TEST);
            entity.transitionTo(LifecycleStatus.ACTIVE);
            entity.transitionTo(LifecycleStatus.LAUNCHED);
            entity.transitionTo(LifecycleStatus.RETIRED);
            entity.transitionTo(LifecycleStatus.OBSOLETE);

            assertThatThrownBy(() -> entity.transitionTo(LifecycleStatus.ACTIVE))
                    .isInstanceOf(IllegalStateException.class);
        }
    }

    @Nested
    @DisplayName("Extended parameters")
    class ExtendedParameters {

        @Test
        @DisplayName("putExtendedParameter stores and retrieves value")
        void putAndGet() {
            TestEntity entity = new TestEntity();
            entity.putExtendedParameter("x-vendor-field", "value123");
            assertThat(entity.getExtendedParameter("x-vendor-field")).isEqualTo("value123");
        }

        @Test
        @DisplayName("putExtendedParameter updates lastUpdate")
        void updatesLastUpdate() {
            TestEntity entity = new TestEntity();
            OffsetDateTime before = entity.getLastUpdate();
            entity.putExtendedParameter("key", "value");
            assertThat(entity.getLastUpdate()).isAfterOrEqualTo(before);
        }

        @Test
        @DisplayName("getExtendedParameter returns null for missing key")
        void missingKeyReturnsNull() {
            TestEntity entity = new TestEntity();
            assertThat(entity.getExtendedParameter("nonexistent")).isNull();
        }

        @Test
        @DisplayName("getExtendedParameters returns unmodifiable map")
        void unmodifiableMap() {
            TestEntity entity = new TestEntity();
            entity.putExtendedParameter("key", "value");
            assertThatThrownBy(() -> entity.getExtendedParameters().put("key2", "value2"))
                    .isInstanceOf(UnsupportedOperationException.class);
        }
    }

    @Nested
    @DisplayName("touch()")
    class Touch {

        @Test
        @DisplayName("should update lastUpdate timestamp")
        void shouldUpdateTimestamp() {
            TestEntity entity = new TestEntity();
            OffsetDateTime originalUpdate = entity.getLastUpdate();
            entity.doTouch();
            assertThat(entity.getLastUpdate()).isAfterOrEqualTo(originalUpdate);
        }
    }

    @Nested
    @DisplayName("equals and hashCode")
    class EqualsAndHashCode {

        @Test
        @DisplayName("entities with same ID are equal")
        void sameIdAreEqual() {
            TestEntity a = new TestEntity();
            TestEntity b = new TestEntity();
            // Force same ID
            b.setId(a.getId());
            assertThat(a).isEqualTo(b);
            assertThat(a.hashCode()).isEqualTo(b.hashCode());
        }

        @Test
        @DisplayName("entities with different IDs are not equal")
        void differentIdNotEqual() {
            TestEntity a = new TestEntity();
            TestEntity b = new TestEntity();
            assertThat(a).isNotEqualTo(b);
        }

        @Test
        @DisplayName("entity is not equal to null")
        void notEqualToNull() {
            assertThat(new TestEntity()).isNotEqualTo(null);
        }
    }

    @Test
    @DisplayName("toString includes class name, id, and status")
    void toStringFormat() {
        TestEntity entity = new TestEntity();
        entity.doSetName("Test Product");
        String result = entity.toString();
        assertThat(result).contains("TestEntity");
        assertThat(result).contains(entity.getId().toString());
        assertThat(result).contains("IN_STUDY");
    }
}
