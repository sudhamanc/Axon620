package com.axon.catalog.domain.event;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;
import java.util.Map;

/**
 * Domain events for ProductOffering entity lifecycle changes.
 * Covers TMF 620 product offering create/change/stateChange/delete events.
 */
@Getter
@SuperBuilder
@NoArgsConstructor
public class ProductOfferingEvent extends DomainEvent {

    private String offeringName;
    private String lifecycleStatus;
    private String previousLifecycleStatus;
    private String catalogId;
    private List<String> categoryIds;
    private String specificationId;
    private boolean isBundle;
    private List<String> bundledOfferingIds;
    private Map<String, Object> changedFields;

    public enum Action {
        CREATE("Create"),
        ATTRIBUTE_VALUE_CHANGE("AttributeValueChange"),
        STATE_CHANGE("StateChange"),
        DELETE("Delete");

        @Getter
        private final String value;

        Action(String value) {
            this.value = value;
        }
    }

    public static ProductOfferingEvent create(String offeringId, String name, String catalogId,
                                               boolean isBundle, String performedBy) {
        ProductOfferingEvent event = ProductOfferingEvent.builder()
                .entityId(offeringId)
                .offeringName(name)
                .catalogId(catalogId)
                .isBundle(isBundle)
                .lifecycleStatus("In design")
                .performedBy(performedBy)
                .build();
        event.initDefaults("ProductOffering", Action.CREATE.getValue());
        return event;
    }

    public static ProductOfferingEvent stateChange(String offeringId, String name,
                                                    String previousStatus, String newStatus, String performedBy) {
        ProductOfferingEvent event = ProductOfferingEvent.builder()
                .entityId(offeringId)
                .offeringName(name)
                .previousLifecycleStatus(previousStatus)
                .lifecycleStatus(newStatus)
                .performedBy(performedBy)
                .build();
        event.initDefaults("ProductOffering", Action.STATE_CHANGE.getValue());
        return event;
    }

    public static ProductOfferingEvent attributeValueChange(String offeringId, String name,
                                                             Map<String, Object> changedFields, String performedBy) {
        ProductOfferingEvent event = ProductOfferingEvent.builder()
                .entityId(offeringId)
                .offeringName(name)
                .changedFields(changedFields)
                .performedBy(performedBy)
                .build();
        event.initDefaults("ProductOffering", Action.ATTRIBUTE_VALUE_CHANGE.getValue());
        return event;
    }

    public static ProductOfferingEvent delete(String offeringId, String name, String performedBy) {
        ProductOfferingEvent event = ProductOfferingEvent.builder()
                .entityId(offeringId)
                .offeringName(name)
                .performedBy(performedBy)
                .build();
        event.initDefaults("ProductOffering", Action.DELETE.getValue());
        return event;
    }
}
