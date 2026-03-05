package com.axon.catalog.domain.event;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import java.time.temporal.ChronoUnit;

@DisplayName("CatalogEvent")
class CatalogEventTest {

    @Nested
    @DisplayName("create()")
    class Create {

        @Test
        @DisplayName("should set catalog name and version")
        void shouldSetCatalogFields() {
            CatalogEvent event = CatalogEvent.create("cat-001", "Enterprise Catalog", "1.0", "admin");
            assertThat(event.getCatalogName()).isEqualTo("Enterprise Catalog");
            assertThat(event.getCatalogVersion()).isEqualTo("1.0");
        }

        @Test
        @DisplayName("should set entityId")
        void shouldSetEntityId() {
            CatalogEvent event = CatalogEvent.create("cat-001", "Catalog", "1.0", "admin");
            assertThat(event.getEntityId()).isEqualTo("cat-001");
        }

        @Test
        @DisplayName("should set lifecycle status to 'In design'")
        void shouldSetLifecycleStatus() {
            CatalogEvent event = CatalogEvent.create("cat-001", "Catalog", "1.0", "admin");
            assertThat(event.getLifecycleStatus()).isEqualTo("In design");
        }

        @Test
        @DisplayName("should set performedBy")
        void shouldSetPerformedBy() {
            CatalogEvent event = CatalogEvent.create("cat-001", "Catalog", "1.0", "john.doe");
            assertThat(event.getPerformedBy()).isEqualTo("john.doe");
        }

        @Test
        @DisplayName("should auto-generate eventId")
        void shouldAutoGenerateEventId() {
            CatalogEvent event = CatalogEvent.create("cat-001", "Catalog", "1.0", "admin");
            assertThat(event.getEventId()).isNotNull().isNotBlank();
        }

        @Test
        @DisplayName("should auto-generate eventTime close to now")
        void shouldAutoGenerateEventTime() {
            OffsetDateTime before = OffsetDateTime.now();
            CatalogEvent event = CatalogEvent.create("cat-001", "Catalog", "1.0", "admin");
            assertThat(event.getEventTime()).isCloseTo(before, within(2, ChronoUnit.SECONDS));
        }

        @Test
        @DisplayName("should set action to Create")
        void shouldSetAction() {
            CatalogEvent event = CatalogEvent.create("cat-001", "Catalog", "1.0", "admin");
            assertThat(event.getAction()).isEqualTo("Create");
        }

        @Test
        @DisplayName("should set entityType to Catalog")
        void shouldSetEntityType() {
            CatalogEvent event = CatalogEvent.create("cat-001", "Catalog", "1.0", "admin");
            assertThat(event.getEntityType()).isEqualTo("Catalog");
        }

        @Test
        @DisplayName("should set eventType to CatalogCreateEvent")
        void shouldSetEventType() {
            CatalogEvent event = CatalogEvent.create("cat-001", "Catalog", "1.0", "admin");
            assertThat(event.getEventType()).isEqualTo("CatalogCreateEvent");
        }

        @Test
        @DisplayName("should set domain to productCatalogManagement")
        void shouldSetDomain() {
            CatalogEvent event = CatalogEvent.create("cat-001", "Catalog", "1.0", "admin");
            assertThat(event.getDomain()).isEqualTo("productCatalogManagement");
        }

        @Test
        @DisplayName("should set source to catalog-service")
        void shouldSetSource() {
            CatalogEvent event = CatalogEvent.create("cat-001", "Catalog", "1.0", "admin");
            assertThat(event.getSource()).isEqualTo("catalog-service");
        }

        @Test
        @DisplayName("two create events should have different eventIds")
        void shouldGenerateUniqueEventIds() {
            CatalogEvent event1 = CatalogEvent.create("cat-001", "Catalog", "1.0", "admin");
            CatalogEvent event2 = CatalogEvent.create("cat-002", "Catalog2", "1.0", "admin");
            assertThat(event1.getEventId()).isNotEqualTo(event2.getEventId());
        }
    }

    @Nested
    @DisplayName("stateChange()")
    class StateChange {

        @Test
        @DisplayName("should set previous and new lifecycle status")
        void shouldSetStatusFields() {
            CatalogEvent event = CatalogEvent.stateChange("cat-001", "Catalog",
                    "In design", "Active", "admin");
            assertThat(event.getPreviousLifecycleStatus()).isEqualTo("In design");
            assertThat(event.getLifecycleStatus()).isEqualTo("Active");
        }

        @Test
        @DisplayName("should set action to StateChange")
        void shouldSetAction() {
            CatalogEvent event = CatalogEvent.stateChange("cat-001", "Catalog",
                    "In design", "Active", "admin");
            assertThat(event.getAction()).isEqualTo("StateChange");
        }

        @Test
        @DisplayName("should set eventType to CatalogStateChangeEvent")
        void shouldSetEventType() {
            CatalogEvent event = CatalogEvent.stateChange("cat-001", "Catalog",
                    "In design", "Active", "admin");
            assertThat(event.getEventType()).isEqualTo("CatalogStateChangeEvent");
        }

        @Test
        @DisplayName("should auto-generate eventId and eventTime")
        void shouldAutoGenerateMetadata() {
            CatalogEvent event = CatalogEvent.stateChange("cat-001", "Catalog",
                    "In design", "Active", "admin");
            assertThat(event.getEventId()).isNotNull().isNotBlank();
            assertThat(event.getEventTime()).isNotNull();
        }
    }

    @Nested
    @DisplayName("attributeValueChange()")
    class AttributeValueChange {

        @Test
        @DisplayName("should capture changed fields map")
        void shouldCaptureChangedFields() {
            Map<String, Object> changes = Map.of("name", "Updated Catalog", "description", "New desc");
            CatalogEvent event = CatalogEvent.attributeValueChange("cat-001", "Catalog", changes, "admin");
            assertThat(event.getChangedFields()).containsEntry("name", "Updated Catalog");
            assertThat(event.getChangedFields()).containsEntry("description", "New desc");
        }

        @Test
        @DisplayName("should set action to AttributeValueChange")
        void shouldSetAction() {
            CatalogEvent event = CatalogEvent.attributeValueChange("cat-001", "Catalog",
                    Map.of("name", "val"), "admin");
            assertThat(event.getAction()).isEqualTo("AttributeValueChange");
        }

        @Test
        @DisplayName("should set eventType to CatalogAttributeValueChangeEvent")
        void shouldSetEventType() {
            CatalogEvent event = CatalogEvent.attributeValueChange("cat-001", "Catalog",
                    Map.of("name", "val"), "admin");
            assertThat(event.getEventType()).isEqualTo("CatalogAttributeValueChangeEvent");
        }

        @Test
        @DisplayName("should handle null changed fields")
        void shouldHandleNullChangedFields() {
            CatalogEvent event = CatalogEvent.attributeValueChange("cat-001", "Catalog", null, "admin");
            assertThat(event.getChangedFields()).isNull();
            assertThat(event.getEventId()).isNotNull();
        }
    }

    @Nested
    @DisplayName("delete()")
    class Delete {

        @Test
        @DisplayName("should set action to Delete")
        void shouldSetAction() {
            CatalogEvent event = CatalogEvent.delete("cat-001", "Catalog", "admin");
            assertThat(event.getAction()).isEqualTo("Delete");
        }

        @Test
        @DisplayName("should set eventType to CatalogDeleteEvent")
        void shouldSetEventType() {
            CatalogEvent event = CatalogEvent.delete("cat-001", "Catalog", "admin");
            assertThat(event.getEventType()).isEqualTo("CatalogDeleteEvent");
        }

        @Test
        @DisplayName("should set entityId and catalogName")
        void shouldSetFields() {
            CatalogEvent event = CatalogEvent.delete("cat-001", "Enterprise Catalog", "admin");
            assertThat(event.getEntityId()).isEqualTo("cat-001");
            assertThat(event.getCatalogName()).isEqualTo("Enterprise Catalog");
        }

        @Test
        @DisplayName("should auto-generate eventId and eventTime")
        void shouldAutoGenerateMetadata() {
            CatalogEvent event = CatalogEvent.delete("cat-001", "Catalog", "admin");
            assertThat(event.getEventId()).isNotNull().isNotBlank();
            assertThat(event.getEventTime()).isNotNull();
        }
    }

    @Nested
    @DisplayName("getTopicName()")
    class GetTopicName {

        @Test
        @DisplayName("create event topic should be tmf620.catalog.create")
        void createEventTopic() {
            CatalogEvent event = CatalogEvent.create("cat-001", "Catalog", "1.0", "admin");
            assertThat(event.getTopicName()).isEqualTo("tmf620.catalog.create");
        }

        @Test
        @DisplayName("stateChange event topic should be tmf620.catalog.statechange")
        void stateChangeEventTopic() {
            CatalogEvent event = CatalogEvent.stateChange("cat-001", "Catalog",
                    "In design", "Active", "admin");
            assertThat(event.getTopicName()).isEqualTo("tmf620.catalog.statechange");
        }

        @Test
        @DisplayName("attributeValueChange event topic should be tmf620.catalog.attributevaluechange")
        void attributeValueChangeEventTopic() {
            CatalogEvent event = CatalogEvent.attributeValueChange("cat-001", "Catalog",
                    null, "admin");
            assertThat(event.getTopicName()).isEqualTo("tmf620.catalog.attributevaluechange");
        }

        @Test
        @DisplayName("delete event topic should be tmf620.catalog.delete")
        void deleteEventTopic() {
            CatalogEvent event = CatalogEvent.delete("cat-001", "Catalog", "admin");
            assertThat(event.getTopicName()).isEqualTo("tmf620.catalog.delete");
        }
    }

    @Test
    @DisplayName("getAggregateKey should return the entityId")
    void aggregateKeyIsEntityId() {
        CatalogEvent event = CatalogEvent.create("cat-xyz", "Catalog", "1.0", "admin");
        assertThat(event.getAggregateKey()).isEqualTo("cat-xyz");
    }
}
