package com.axon.catalog.domain.model.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("EntityId value object")
class EntityIdTest {

    @Nested
    @DisplayName("generate()")
    class Generate {

        @Test
        @DisplayName("should create a non-null EntityId")
        void shouldCreateNonNull() {
            EntityId id = EntityId.generate();
            assertThat(id).isNotNull();
            assertThat(id.value()).isNotNull();
        }

        @Test
        @DisplayName("should produce unique IDs on successive calls")
        void shouldProduceUniqueIds() {
            Set<EntityId> ids = new HashSet<>();
            for (int i = 0; i < 100; i++) {
                ids.add(EntityId.generate());
            }
            assertThat(ids).hasSize(100);
        }
    }

    @Nested
    @DisplayName("of(UUID)")
    class OfUuid {

        @Test
        @DisplayName("should wrap the given UUID")
        void shouldWrapUuid() {
            UUID uuid = UUID.randomUUID();
            EntityId id = EntityId.of(uuid);
            assertThat(id.value()).isEqualTo(uuid);
        }

        @Test
        @DisplayName("should throw NullPointerException for null UUID")
        void shouldThrowForNullUuid() {
            assertThatThrownBy(() -> EntityId.of((UUID) null))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    @Nested
    @DisplayName("of(String)")
    class OfString {

        @Test
        @DisplayName("should parse a valid UUID string")
        void shouldParseValidString() {
            UUID uuid = UUID.randomUUID();
            EntityId id = EntityId.of(uuid.toString());
            assertThat(id.value()).isEqualTo(uuid);
        }

        @Test
        @DisplayName("should throw NullPointerException for null string")
        void shouldThrowForNullString() {
            assertThatThrownBy(() -> EntityId.of((String) null))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("should throw IllegalArgumentException for invalid UUID string")
        void shouldThrowForInvalidString() {
            assertThatThrownBy(() -> EntityId.of("not-a-uuid"))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("should throw for empty string")
        void shouldThrowForEmptyString() {
            assertThatThrownBy(() -> EntityId.of(""))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("equals and hashCode")
    class EqualsAndHashCode {

        @Test
        @DisplayName("two EntityIds wrapping the same UUID should be equal")
        void sameUuidShouldBeEqual() {
            UUID uuid = UUID.randomUUID();
            EntityId a = EntityId.of(uuid);
            EntityId b = EntityId.of(uuid);
            assertThat(a).isEqualTo(b);
            assertThat(a.hashCode()).isEqualTo(b.hashCode());
        }

        @Test
        @DisplayName("two EntityIds wrapping different UUIDs should not be equal")
        void differentUuidShouldNotBeEqual() {
            EntityId a = EntityId.generate();
            EntityId b = EntityId.generate();
            assertThat(a).isNotEqualTo(b);
        }

        @Test
        @DisplayName("EntityId should not equal null")
        void shouldNotEqualNull() {
            assertThat(EntityId.generate()).isNotEqualTo(null);
        }

        @Test
        @DisplayName("EntityId should not equal a different type")
        void shouldNotEqualDifferentType() {
            EntityId id = EntityId.generate();
            assertThat(id).isNotEqualTo(id.value());
        }

        @Test
        @DisplayName("reflexive equality")
        void reflexive() {
            EntityId id = EntityId.generate();
            assertThat(id).isEqualTo(id);
        }
    }

    @Nested
    @DisplayName("compareTo")
    class CompareToTests {

        @Test
        @DisplayName("comparing same UUID should return zero")
        void sameUuidComparesToZero() {
            UUID uuid = UUID.randomUUID();
            EntityId a = EntityId.of(uuid);
            EntityId b = EntityId.of(uuid);
            assertThat(a.compareTo(b)).isZero();
        }

        @Test
        @DisplayName("comparing different UUIDs should return non-zero")
        void differentUuidsCompareNonZero() {
            EntityId a = EntityId.generate();
            EntityId b = EntityId.generate();
            assertThat(a.compareTo(b)).isNotZero();
        }
    }

    @Test
    @DisplayName("toString returns the UUID string representation")
    void toStringReturnsUuidString() {
        UUID uuid = UUID.randomUUID();
        EntityId id = EntityId.of(uuid);
        assertThat(id.toString()).isEqualTo(uuid.toString());
    }
}
