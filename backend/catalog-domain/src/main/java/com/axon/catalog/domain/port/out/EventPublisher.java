package com.axon.catalog.domain.port.out;

import com.axon.catalog.domain.event.DomainEvent;

public interface EventPublisher {
    void publish(DomainEvent event);
}
