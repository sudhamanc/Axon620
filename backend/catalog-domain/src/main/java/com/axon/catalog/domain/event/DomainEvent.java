package com.axon.catalog.domain.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Base class for all domain events in the TMF 620 Product Catalog system.
 * Events follow the TMF Event Management pattern (TMF 688).
 */
@Getter
@SuperBuilder
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "eventType")
@JsonSubTypes({
        @JsonSubTypes.Type(value = CatalogEvent.class, name = "CatalogEvent"),
        @JsonSubTypes.Type(value = ProductOfferingEvent.class, name = "ProductOfferingEvent"),
        @JsonSubTypes.Type(value = ProductSpecificationEvent.class, name = "ProductSpecificationEvent"),
        @JsonSubTypes.Type(value = ProductOfferingPriceEvent.class, name = "ProductOfferingPriceEvent"),
        @JsonSubTypes.Type(value = CategoryEvent.class, name = "CategoryEvent")
})
public abstract class DomainEvent {

    private String eventId;
    private OffsetDateTime eventTime;
    private String eventType;
    private String correlationId;
    private String domain;
    private String source;
    private String entityId;
    private String entityType;
    private String action;
    private String performedBy;

    /**
     * Initialize default event metadata.
     */
    protected void initDefaults(String entityType, String action) {
        if (this.eventId == null) {
            this.eventId = UUID.randomUUID().toString();
        }
        if (this.eventTime == null) {
            this.eventTime = OffsetDateTime.now();
        }
        if (this.domain == null) {
            this.domain = "productCatalogManagement";
        }
        if (this.source == null) {
            this.source = "catalog-service";
        }
        this.entityType = entityType;
        this.action = action;
        this.eventType = entityType + action + "Event";
    }

    /**
     * Returns the Kafka topic name for this event following TMF conventions.
     */
    public String getTopicName() {
        return "tmf620." + entityType.toLowerCase() + "." + action.toLowerCase();
    }

    /**
     * Returns the aggregate root identifier for event ordering.
     */
    public String getAggregateKey() {
        return entityId;
    }
}
