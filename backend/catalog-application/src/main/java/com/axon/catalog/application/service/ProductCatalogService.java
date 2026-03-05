package com.axon.catalog.application.service;

import com.axon.catalog.domain.event.CatalogEvent;
import com.axon.catalog.domain.model.LifecycleStatus;
import com.axon.catalog.domain.model.ProductCatalog;
import com.axon.catalog.domain.port.out.EventPublisher;
import com.axon.catalog.domain.port.out.ProductCatalogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ProductCatalogService {

    private final ProductCatalogRepository repository;
    private final EventPublisher eventPublisher;

    public ProductCatalogService(ProductCatalogRepository repository, EventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    public ProductCatalog create(ProductCatalog catalog) {
        catalog.setId(UUID.randomUUID().toString());
        OffsetDateTime now = OffsetDateTime.now();
        catalog.setCreatedAt(now);
        catalog.setLastUpdate(now);
        catalog.setLastModifiedAt(now);
        if (catalog.getLifecycleStatus() == null) {
            catalog.setLifecycleStatus(LifecycleStatus.IN_DESIGN.getTmfValue());
        }
        if (catalog.getVersion() == null) {
            catalog.setVersion("1.0");
        }
        catalog.setHref("/productCatalogManagement/v4/catalog/" + catalog.getId());

        ProductCatalog saved = repository.save(catalog);
        eventPublisher.publish(CatalogEvent.create(saved.getId(), saved.getName(),
                saved.getVersion(), saved.getCreatedBy()));
        return saved;
    }

    @Transactional(readOnly = true)
    public ProductCatalog findById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("ProductCatalog not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<ProductCatalog> findAll() {
        return repository.findAll();
    }

    public ProductCatalog update(String id, ProductCatalog patch) {
        ProductCatalog existing = findById(id);

        if (patch.getName() != null) existing.setName(patch.getName());
        if (patch.getDescription() != null) existing.setDescription(patch.getDescription());
        if (patch.getVersion() != null) existing.setVersion(patch.getVersion());
        if (patch.getCatalogType() != null) existing.setCatalogType(patch.getCatalogType());
        if (patch.getValidForStart() != null) existing.setValidForStart(patch.getValidForStart());
        if (patch.getValidForEnd() != null) existing.setValidForEnd(patch.getValidForEnd());
        if (patch.getCategoryIds() != null) existing.setCategoryIds(patch.getCategoryIds());
        if (patch.getRelatedParties() != null) existing.setRelatedParties(patch.getRelatedParties());
        if (patch.getAdditionalProperties() != null) existing.setAdditionalProperties(patch.getAdditionalProperties());
        if (patch.getLastModifiedBy() != null) existing.setLastModifiedBy(patch.getLastModifiedBy());

        OffsetDateTime now = OffsetDateTime.now();
        existing.setLastUpdate(now);
        existing.setLastModifiedAt(now);

        ProductCatalog saved = repository.save(existing);
        eventPublisher.publish(CatalogEvent.attributeValueChange(saved.getId(), saved.getName(),
                null, saved.getLastModifiedBy()));
        return saved;
    }

    public void delete(String id) {
        ProductCatalog existing = findById(id);
        repository.deleteById(id);
        eventPublisher.publish(CatalogEvent.delete(existing.getId(), existing.getName(),
                existing.getLastModifiedBy()));
    }

    public ProductCatalog transitionLifecycle(String id, LifecycleStatus targetStatus) {
        ProductCatalog existing = findById(id);
        LifecycleStatus currentStatus = LifecycleStatus.fromTmfValue(existing.getLifecycleStatus());

        if (!currentStatus.canTransitionTo(targetStatus)) {
            throw new RuntimeException("Invalid lifecycle transition from " + currentStatus.getTmfValue()
                    + " to " + targetStatus.getTmfValue() + " for ProductCatalog " + id);
        }

        String previousStatus = existing.getLifecycleStatus();
        existing.setLifecycleStatus(targetStatus.getTmfValue());
        OffsetDateTime now = OffsetDateTime.now();
        existing.setLastUpdate(now);
        existing.setLastModifiedAt(now);

        ProductCatalog saved = repository.save(existing);
        eventPublisher.publish(CatalogEvent.stateChange(saved.getId(), saved.getName(),
                previousStatus, targetStatus.getTmfValue(), saved.getLastModifiedBy()));
        return saved;
    }
}
