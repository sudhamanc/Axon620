package com.axon.catalog.domain.event;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Map;

/**
 * Domain events for ProductSpecification entity lifecycle changes.
 */
@Getter
@SuperBuilder
@NoArgsConstructor
public class ProductSpecificationEvent extends DomainEvent {

    private String specificationName;
    private String lifecycleStatus;
    private String previousLifecycleStatus;
    private String productType;
    private String brand;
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

    public static ProductSpecificationEvent create(String specId, String name, String productType,
                                                    String performedBy) {
        ProductSpecificationEvent event = ProductSpecificationEvent.builder()
                .entityId(specId)
                .specificationName(name)
                .productType(productType)
                .lifecycleStatus("In design")
                .performedBy(performedBy)
                .build();
        event.initDefaults("ProductSpecification", Action.CREATE.getValue());
        return event;
    }

    public static ProductSpecificationEvent stateChange(String specId, String name,
                                                         String previousStatus, String newStatus, String performedBy) {
        ProductSpecificationEvent event = ProductSpecificationEvent.builder()
                .entityId(specId)
                .specificationName(name)
                .previousLifecycleStatus(previousStatus)
                .lifecycleStatus(newStatus)
                .performedBy(performedBy)
                .build();
        event.initDefaults("ProductSpecification", Action.STATE_CHANGE.getValue());
        return event;
    }

    public static ProductSpecificationEvent attributeValueChange(String specId, String name,
                                                                   Map<String, Object> changedFields,
                                                                   String performedBy) {
        ProductSpecificationEvent event = ProductSpecificationEvent.builder()
                .entityId(specId)
                .specificationName(name)
                .changedFields(changedFields)
                .performedBy(performedBy)
                .build();
        event.initDefaults("ProductSpecification", Action.ATTRIBUTE_VALUE_CHANGE.getValue());
        return event;
    }

    public static ProductSpecificationEvent delete(String specId, String name, String performedBy) {
        ProductSpecificationEvent event = ProductSpecificationEvent.builder()
                .entityId(specId)
                .specificationName(name)
                .performedBy(performedBy)
                .build();
        event.initDefaults("ProductSpecification", Action.DELETE.getValue());
        return event;
    }
}
