package com.axon.catalog.domain.event;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * Domain events for ProductCatalog entity lifecycle changes.
 * Follows TMF 620 event patterns: create, change, stateChange, delete, batch.
 */
@Getter
@SuperBuilder
@NoArgsConstructor
public class CatalogEvent extends DomainEvent {

    private String catalogName;
    private String catalogVersion;
    private String lifecycleStatus;
    private String previousLifecycleStatus;
    private OffsetDateTime validForStart;
    private OffsetDateTime validForEnd;
    private Map<String, Object> changedFields;

    public enum Action {
        CREATE("Create"),
        ATTRIBUTE_VALUE_CHANGE("AttributeValueChange"),
        STATE_CHANGE("StateChange"),
        DELETE("Delete"),
        BATCH_NOTIFICATION("BatchNotification");

        @Getter
        private final String value;

        Action(String value) {
            this.value = value;
        }
    }

    public static CatalogEvent create(String catalogId, String name, String version, String performedBy) {
        CatalogEvent event = CatalogEvent.builder()
                .entityId(catalogId)
                .catalogName(name)
                .catalogVersion(version)
                .lifecycleStatus("In design")
                .performedBy(performedBy)
                .build();
        event.initDefaults("Catalog", Action.CREATE.getValue());
        return event;
    }

    public static CatalogEvent stateChange(String catalogId, String name, String previousStatus,
                                           String newStatus, String performedBy) {
        CatalogEvent event = CatalogEvent.builder()
                .entityId(catalogId)
                .catalogName(name)
                .previousLifecycleStatus(previousStatus)
                .lifecycleStatus(newStatus)
                .performedBy(performedBy)
                .build();
        event.initDefaults("Catalog", Action.STATE_CHANGE.getValue());
        return event;
    }

    public static CatalogEvent attributeValueChange(String catalogId, String name,
                                                     Map<String, Object> changedFields, String performedBy) {
        CatalogEvent event = CatalogEvent.builder()
                .entityId(catalogId)
                .catalogName(name)
                .changedFields(changedFields)
                .performedBy(performedBy)
                .build();
        event.initDefaults("Catalog", Action.ATTRIBUTE_VALUE_CHANGE.getValue());
        return event;
    }

    public static CatalogEvent delete(String catalogId, String name, String performedBy) {
        CatalogEvent event = CatalogEvent.builder()
                .entityId(catalogId)
                .catalogName(name)
                .performedBy(performedBy)
                .build();
        event.initDefaults("Catalog", Action.DELETE.getValue());
        return event;
    }
}
