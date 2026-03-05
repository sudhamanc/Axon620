package com.axon.catalog.application.service;

import com.axon.catalog.domain.event.ProductSpecificationEvent;
import com.axon.catalog.domain.model.LifecycleStatus;
import com.axon.catalog.domain.model.ProductSpecification;
import com.axon.catalog.domain.port.out.EventPublisher;
import com.axon.catalog.domain.port.out.ProductSpecificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ProductSpecificationService {

    private final ProductSpecificationRepository repository;
    private final EventPublisher eventPublisher;

    public ProductSpecificationService(ProductSpecificationRepository repository, EventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    public ProductSpecification create(ProductSpecification spec) {
        spec.setId(UUID.randomUUID().toString());
        OffsetDateTime now = OffsetDateTime.now();
        spec.setCreatedAt(now);
        spec.setLastUpdate(now);
        spec.setLastModifiedAt(now);
        if (spec.getLifecycleStatus() == null) {
            spec.setLifecycleStatus(LifecycleStatus.IN_DESIGN.getTmfValue());
        }
        if (spec.getVersion() == null) {
            spec.setVersion("1.0");
        }
        spec.setHref("/productCatalogManagement/v4/productSpecification/" + spec.getId());

        ProductSpecification saved = repository.save(spec);
        eventPublisher.publish(ProductSpecificationEvent.create(saved.getId(), saved.getName(),
                saved.getProductType(), saved.getCreatedBy()));
        return saved;
    }

    @Transactional(readOnly = true)
    public ProductSpecification findById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("ProductSpecification not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<ProductSpecification> findAll() {
        return repository.findAll();
    }

    public ProductSpecification update(String id, ProductSpecification patch) {
        ProductSpecification existing = findById(id);

        if (patch.getName() != null) existing.setName(patch.getName());
        if (patch.getDescription() != null) existing.setDescription(patch.getDescription());
        if (patch.getVersion() != null) existing.setVersion(patch.getVersion());
        if (patch.getBrand() != null) existing.setBrand(patch.getBrand());
        if (patch.getProductNumber() != null) existing.setProductNumber(patch.getProductNumber());
        if (patch.getProductType() != null) existing.setProductType(patch.getProductType());
        if (patch.getValidForStart() != null) existing.setValidForStart(patch.getValidForStart());
        if (patch.getValidForEnd() != null) existing.setValidForEnd(patch.getValidForEnd());
        if (patch.getProductSpecCharacteristics() != null) existing.setProductSpecCharacteristics(patch.getProductSpecCharacteristics());
        if (patch.getProductSpecRelationships() != null) existing.setProductSpecRelationships(patch.getProductSpecRelationships());
        if (patch.getResourceSpecifications() != null) existing.setResourceSpecifications(patch.getResourceSpecifications());
        if (patch.getServiceSpecifications() != null) existing.setServiceSpecifications(patch.getServiceSpecifications());
        if (patch.getAdditionalProperties() != null) existing.setAdditionalProperties(patch.getAdditionalProperties());
        if (patch.getLastModifiedBy() != null) existing.setLastModifiedBy(patch.getLastModifiedBy());

        OffsetDateTime now = OffsetDateTime.now();
        existing.setLastUpdate(now);
        existing.setLastModifiedAt(now);

        ProductSpecification saved = repository.save(existing);
        eventPublisher.publish(ProductSpecificationEvent.attributeValueChange(saved.getId(), saved.getName(),
                null, saved.getLastModifiedBy()));
        return saved;
    }

    public void delete(String id) {
        ProductSpecification existing = findById(id);
        repository.deleteById(id);
        eventPublisher.publish(ProductSpecificationEvent.delete(existing.getId(), existing.getName(),
                existing.getLastModifiedBy()));
    }

    public ProductSpecification transitionLifecycle(String id, LifecycleStatus targetStatus) {
        ProductSpecification existing = findById(id);
        LifecycleStatus currentStatus = LifecycleStatus.fromTmfValue(existing.getLifecycleStatus());

        if (!currentStatus.canTransitionTo(targetStatus)) {
            throw new RuntimeException("Invalid lifecycle transition from " + currentStatus.getTmfValue()
                    + " to " + targetStatus.getTmfValue() + " for ProductSpecification " + id);
        }

        String previousStatus = existing.getLifecycleStatus();
        existing.setLifecycleStatus(targetStatus.getTmfValue());
        OffsetDateTime now = OffsetDateTime.now();
        existing.setLastUpdate(now);
        existing.setLastModifiedAt(now);

        ProductSpecification saved = repository.save(existing);
        eventPublisher.publish(ProductSpecificationEvent.stateChange(saved.getId(), saved.getName(),
                previousStatus, targetStatus.getTmfValue(), saved.getLastModifiedBy()));
        return saved;
    }
}
