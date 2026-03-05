package com.axon.catalog.domain.event;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Map;

/**
 * Domain events for Category entity lifecycle changes.
 */
@Getter
@SuperBuilder
@NoArgsConstructor
public class CategoryEvent extends DomainEvent {

    private String categoryName;
    private String lifecycleStatus;
    private String previousLifecycleStatus;
    private String parentCategoryId;
    private boolean isRoot;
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

    public static CategoryEvent create(String categoryId, String name, String parentCategoryId,
                                        boolean isRoot, String performedBy) {
        CategoryEvent event = CategoryEvent.builder()
                .entityId(categoryId)
                .categoryName(name)
                .parentCategoryId(parentCategoryId)
                .isRoot(isRoot)
                .lifecycleStatus("In design")
                .performedBy(performedBy)
                .build();
        event.initDefaults("Category", Action.CREATE.getValue());
        return event;
    }

    public static CategoryEvent stateChange(String categoryId, String name,
                                             String previousStatus, String newStatus, String performedBy) {
        CategoryEvent event = CategoryEvent.builder()
                .entityId(categoryId)
                .categoryName(name)
                .previousLifecycleStatus(previousStatus)
                .lifecycleStatus(newStatus)
                .performedBy(performedBy)
                .build();
        event.initDefaults("Category", Action.STATE_CHANGE.getValue());
        return event;
    }

    public static CategoryEvent attributeValueChange(String categoryId, String name,
                                                      Map<String, Object> changedFields, String performedBy) {
        CategoryEvent event = CategoryEvent.builder()
                .entityId(categoryId)
                .categoryName(name)
                .changedFields(changedFields)
                .performedBy(performedBy)
                .build();
        event.initDefaults("Category", Action.ATTRIBUTE_VALUE_CHANGE.getValue());
        return event;
    }

    public static CategoryEvent delete(String categoryId, String name, String performedBy) {
        CategoryEvent event = CategoryEvent.builder()
                .entityId(categoryId)
                .categoryName(name)
                .performedBy(performedBy)
                .build();
        event.initDefaults("Category", Action.DELETE.getValue());
        return event;
    }
}
