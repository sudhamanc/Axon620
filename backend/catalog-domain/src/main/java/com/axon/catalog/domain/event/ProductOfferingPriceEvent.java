package com.axon.catalog.domain.event;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Domain events for ProductOfferingPrice entity lifecycle changes.
 */
@Getter
@SuperBuilder
@NoArgsConstructor
public class ProductOfferingPriceEvent extends DomainEvent {

    private String priceName;
    private String priceType;
    private String lifecycleStatus;
    private String previousLifecycleStatus;
    private BigDecimal amount;
    private String currency;
    private String recurringPeriod;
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

    public static ProductOfferingPriceEvent create(String priceId, String name, String priceType,
                                                    BigDecimal amount, String currency, String performedBy) {
        ProductOfferingPriceEvent event = ProductOfferingPriceEvent.builder()
                .entityId(priceId)
                .priceName(name)
                .priceType(priceType)
                .amount(amount)
                .currency(currency)
                .lifecycleStatus("In design")
                .performedBy(performedBy)
                .build();
        event.initDefaults("ProductOfferingPrice", Action.CREATE.getValue());
        return event;
    }

    public static ProductOfferingPriceEvent stateChange(String priceId, String name,
                                                         String previousStatus, String newStatus,
                                                         String performedBy) {
        ProductOfferingPriceEvent event = ProductOfferingPriceEvent.builder()
                .entityId(priceId)
                .priceName(name)
                .previousLifecycleStatus(previousStatus)
                .lifecycleStatus(newStatus)
                .performedBy(performedBy)
                .build();
        event.initDefaults("ProductOfferingPrice", Action.STATE_CHANGE.getValue());
        return event;
    }

    public static ProductOfferingPriceEvent attributeValueChange(String priceId, String name,
                                                                   Map<String, Object> changedFields,
                                                                   String performedBy) {
        ProductOfferingPriceEvent event = ProductOfferingPriceEvent.builder()
                .entityId(priceId)
                .priceName(name)
                .changedFields(changedFields)
                .performedBy(performedBy)
                .build();
        event.initDefaults("ProductOfferingPrice", Action.ATTRIBUTE_VALUE_CHANGE.getValue());
        return event;
    }

    public static ProductOfferingPriceEvent delete(String priceId, String name, String performedBy) {
        ProductOfferingPriceEvent event = ProductOfferingPriceEvent.builder()
                .entityId(priceId)
                .priceName(name)
                .performedBy(performedBy)
                .build();
        event.initDefaults("ProductOfferingPrice", Action.DELETE.getValue());
        return event;
    }
}
