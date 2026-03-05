package com.axon.catalog.application.service;

import com.axon.catalog.domain.event.ProductOfferingPriceEvent;
import com.axon.catalog.domain.model.LifecycleStatus;
import com.axon.catalog.domain.model.ProductOfferingPrice;
import com.axon.catalog.domain.port.out.EventPublisher;
import com.axon.catalog.domain.port.out.ProductOfferingPriceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ProductOfferingPriceService {

    private final ProductOfferingPriceRepository repository;
    private final EventPublisher eventPublisher;

    public ProductOfferingPriceService(ProductOfferingPriceRepository repository, EventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    public ProductOfferingPrice create(ProductOfferingPrice price) {
        price.setId(UUID.randomUUID().toString());
        OffsetDateTime now = OffsetDateTime.now();
        price.setCreatedAt(now);
        price.setLastUpdate(now);
        price.setLastModifiedAt(now);
        if (price.getLifecycleStatus() == null) {
            price.setLifecycleStatus(LifecycleStatus.IN_DESIGN.getTmfValue());
        }
        if (price.getVersion() == null) {
            price.setVersion("1.0");
        }
        price.setHref("/productCatalogManagement/v4/productOfferingPrice/" + price.getId());

        ProductOfferingPrice saved = repository.save(price);
        eventPublisher.publish(ProductOfferingPriceEvent.create(saved.getId(), saved.getName(),
                saved.getPriceType(), saved.getAmount(), saved.getCurrency(), saved.getCreatedBy()));
        return saved;
    }

    @Transactional(readOnly = true)
    public ProductOfferingPrice findById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("ProductOfferingPrice not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<ProductOfferingPrice> findAll() {
        return repository.findAll();
    }

    public ProductOfferingPrice update(String id, ProductOfferingPrice patch) {
        ProductOfferingPrice existing = findById(id);

        if (patch.getName() != null) existing.setName(patch.getName());
        if (patch.getDescription() != null) existing.setDescription(patch.getDescription());
        if (patch.getVersion() != null) existing.setVersion(patch.getVersion());
        if (patch.getPriceType() != null) existing.setPriceType(patch.getPriceType());
        if (patch.getRecurringChargePeriodType() != null) existing.setRecurringChargePeriodType(patch.getRecurringChargePeriodType());
        if (patch.getRecurringChargePeriodLength() != 0) existing.setRecurringChargePeriodLength(patch.getRecurringChargePeriodLength());
        if (patch.getPercentage() != null) existing.setPercentage(patch.getPercentage());
        if (patch.getAmount() != null) existing.setAmount(patch.getAmount());
        if (patch.getCurrency() != null) existing.setCurrency(patch.getCurrency());
        if (patch.getUnitOfMeasure() != null) existing.setUnitOfMeasure(patch.getUnitOfMeasure());
        if (patch.getValidForStart() != null) existing.setValidForStart(patch.getValidForStart());
        if (patch.getValidForEnd() != null) existing.setValidForEnd(patch.getValidForEnd());
        if (patch.getPriceAlterations() != null) existing.setPriceAlterations(patch.getPriceAlterations());
        if (patch.getPriceTiers() != null) existing.setPriceTiers(patch.getPriceTiers());
        if (patch.getTaxItems() != null) existing.setTaxItems(patch.getTaxItems());
        if (patch.getConditions() != null) existing.setConditions(patch.getConditions());
        if (patch.getProductOfferingId() != null) existing.setProductOfferingId(patch.getProductOfferingId());
        if (patch.getConstraintIds() != null) existing.setConstraintIds(patch.getConstraintIds());
        if (patch.getAdditionalProperties() != null) existing.setAdditionalProperties(patch.getAdditionalProperties());
        if (patch.getLastModifiedBy() != null) existing.setLastModifiedBy(patch.getLastModifiedBy());

        existing.setBundle(patch.isBundle());

        OffsetDateTime now = OffsetDateTime.now();
        existing.setLastUpdate(now);
        existing.setLastModifiedAt(now);

        ProductOfferingPrice saved = repository.save(existing);
        eventPublisher.publish(ProductOfferingPriceEvent.attributeValueChange(saved.getId(), saved.getName(),
                null, saved.getLastModifiedBy()));
        return saved;
    }

    public void delete(String id) {
        ProductOfferingPrice existing = findById(id);
        repository.deleteById(id);
        eventPublisher.publish(ProductOfferingPriceEvent.delete(existing.getId(), existing.getName(),
                existing.getLastModifiedBy()));
    }

    public ProductOfferingPrice transitionLifecycle(String id, LifecycleStatus targetStatus) {
        ProductOfferingPrice existing = findById(id);
        LifecycleStatus currentStatus = LifecycleStatus.fromTmfValue(existing.getLifecycleStatus());

        if (!currentStatus.canTransitionTo(targetStatus)) {
            throw new RuntimeException("Invalid lifecycle transition from " + currentStatus.getTmfValue()
                    + " to " + targetStatus.getTmfValue() + " for ProductOfferingPrice " + id);
        }

        String previousStatus = existing.getLifecycleStatus();
        existing.setLifecycleStatus(targetStatus.getTmfValue());
        OffsetDateTime now = OffsetDateTime.now();
        existing.setLastUpdate(now);
        existing.setLastModifiedAt(now);

        ProductOfferingPrice saved = repository.save(existing);
        eventPublisher.publish(ProductOfferingPriceEvent.stateChange(saved.getId(), saved.getName(),
                previousStatus, targetStatus.getTmfValue(), saved.getLastModifiedBy()));
        return saved;
    }
}
