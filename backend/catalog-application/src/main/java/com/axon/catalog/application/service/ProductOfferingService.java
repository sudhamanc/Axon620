package com.axon.catalog.application.service;

import com.axon.catalog.domain.event.ProductOfferingEvent;
import com.axon.catalog.domain.model.LifecycleStatus;
import com.axon.catalog.domain.model.ProductOffering;
import com.axon.catalog.domain.port.out.EventPublisher;
import com.axon.catalog.domain.port.out.ProductOfferingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ProductOfferingService {

    private final ProductOfferingRepository repository;
    private final EventPublisher eventPublisher;

    public ProductOfferingService(ProductOfferingRepository repository, EventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    public ProductOffering create(ProductOffering offering) {
        offering.setId(UUID.randomUUID().toString());
        OffsetDateTime now = OffsetDateTime.now();
        offering.setCreatedAt(now);
        offering.setLastUpdate(now);
        offering.setLastModifiedAt(now);
        if (offering.getLifecycleStatus() == null) {
            offering.setLifecycleStatus(LifecycleStatus.IN_DESIGN.getTmfValue());
        }
        if (offering.getVersion() == null) {
            offering.setVersion("1.0");
        }
        offering.setHref("/productCatalogManagement/v4/productOffering/" + offering.getId());

        ProductOffering saved = repository.save(offering);
        eventPublisher.publish(ProductOfferingEvent.create(saved.getId(), saved.getName(),
                saved.getCatalogId(), saved.isBundle(), saved.getCreatedBy()));
        return saved;
    }

    @Transactional(readOnly = true)
    public ProductOffering findById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("ProductOffering not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<ProductOffering> findAll() {
        return repository.findAll();
    }

    public ProductOffering update(String id, ProductOffering patch) {
        ProductOffering existing = findById(id);

        if (patch.getName() != null) existing.setName(patch.getName());
        if (patch.getDescription() != null) existing.setDescription(patch.getDescription());
        if (patch.getVersion() != null) existing.setVersion(patch.getVersion());
        if (patch.getStatusReason() != null) existing.setStatusReason(patch.getStatusReason());
        if (patch.getValidForStart() != null) existing.setValidForStart(patch.getValidForStart());
        if (patch.getValidForEnd() != null) existing.setValidForEnd(patch.getValidForEnd());
        if (patch.getCatalogId() != null) existing.setCatalogId(patch.getCatalogId());
        if (patch.getCategoryIds() != null) existing.setCategoryIds(patch.getCategoryIds());
        if (patch.getProductSpecificationId() != null) existing.setProductSpecificationId(patch.getProductSpecificationId());
        if (patch.getProductOfferingPriceIds() != null) existing.setProductOfferingPriceIds(patch.getProductOfferingPriceIds());
        if (patch.getBundledProductOfferings() != null) existing.setBundledProductOfferings(patch.getBundledProductOfferings());
        if (patch.getProductOfferingRelationships() != null) existing.setProductOfferingRelationships(patch.getProductOfferingRelationships());
        if (patch.getServiceLevelAgreements() != null) existing.setServiceLevelAgreements(patch.getServiceLevelAgreements());
        if (patch.getChannels() != null) existing.setChannels(patch.getChannels());
        if (patch.getMarketSegments() != null) existing.setMarketSegments(patch.getMarketSegments());
        if (patch.getRegions() != null) existing.setRegions(patch.getRegions());
        if (patch.getPlaces() != null) existing.setPlaces(patch.getPlaces());
        if (patch.getCharacteristics() != null) existing.setCharacteristics(patch.getCharacteristics());
        if (patch.getConstraints() != null) existing.setConstraints(patch.getConstraints());
        if (patch.getAdditionalProperties() != null) existing.setAdditionalProperties(patch.getAdditionalProperties());
        if (patch.getLastModifiedBy() != null) existing.setLastModifiedBy(patch.getLastModifiedBy());

        // Boolean fields always apply from patch (use explicit setter if provided)
        existing.setBundle(patch.isBundle());
        existing.setSellable(patch.isSellable());

        OffsetDateTime now = OffsetDateTime.now();
        existing.setLastUpdate(now);
        existing.setLastModifiedAt(now);

        ProductOffering saved = repository.save(existing);
        eventPublisher.publish(ProductOfferingEvent.attributeValueChange(saved.getId(), saved.getName(),
                null, saved.getLastModifiedBy()));
        return saved;
    }

    public void delete(String id) {
        ProductOffering existing = findById(id);
        repository.deleteById(id);
        eventPublisher.publish(ProductOfferingEvent.delete(existing.getId(), existing.getName(),
                existing.getLastModifiedBy()));
    }

    public ProductOffering transitionLifecycle(String id, LifecycleStatus targetStatus) {
        ProductOffering existing = findById(id);
        LifecycleStatus currentStatus = LifecycleStatus.fromTmfValue(existing.getLifecycleStatus());

        if (!currentStatus.canTransitionTo(targetStatus)) {
            throw new RuntimeException("Invalid lifecycle transition from " + currentStatus.getTmfValue()
                    + " to " + targetStatus.getTmfValue() + " for ProductOffering " + id);
        }

        String previousStatus = existing.getLifecycleStatus();
        existing.setLifecycleStatus(targetStatus.getTmfValue());
        OffsetDateTime now = OffsetDateTime.now();
        existing.setLastUpdate(now);
        existing.setLastModifiedAt(now);

        ProductOffering saved = repository.save(existing);
        eventPublisher.publish(ProductOfferingEvent.stateChange(saved.getId(), saved.getName(),
                previousStatus, targetStatus.getTmfValue(), saved.getLastModifiedBy()));
        return saved;
    }
}
