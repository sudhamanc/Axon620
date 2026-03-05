package com.axon.catalog.application.service;

import com.axon.catalog.domain.event.CategoryEvent;
import com.axon.catalog.domain.model.Category;
import com.axon.catalog.domain.model.LifecycleStatus;
import com.axon.catalog.domain.port.out.CategoryRepository;
import com.axon.catalog.domain.port.out.EventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository repository;
    private final EventPublisher eventPublisher;

    public CategoryService(CategoryRepository repository, EventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    public Category create(Category category) {
        category.setId(UUID.randomUUID().toString());
        OffsetDateTime now = OffsetDateTime.now();
        category.setCreatedAt(now);
        category.setLastUpdate(now);
        category.setLastModifiedAt(now);
        if (category.getLifecycleStatus() == null) {
            category.setLifecycleStatus(LifecycleStatus.IN_DESIGN.getTmfValue());
        }
        if (category.getVersion() == null) {
            category.setVersion("1.0");
        }
        category.setHref("/productCatalogManagement/v4/category/" + category.getId());

        if (category.getParentCategoryId() == null || category.getParentCategoryId().isEmpty()) {
            category.setRoot(true);
        }

        Category saved = repository.save(category);
        eventPublisher.publish(CategoryEvent.create(saved.getId(), saved.getName(),
                saved.getParentCategoryId(), saved.isRoot(), saved.getCreatedBy()));
        return saved;
    }

    @Transactional(readOnly = true)
    public Category findById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return repository.findAll();
    }

    public Category update(String id, Category patch) {
        Category existing = findById(id);

        if (patch.getName() != null) existing.setName(patch.getName());
        if (patch.getDescription() != null) existing.setDescription(patch.getDescription());
        if (patch.getVersion() != null) existing.setVersion(patch.getVersion());
        if (patch.getValidForStart() != null) existing.setValidForStart(patch.getValidForStart());
        if (patch.getValidForEnd() != null) existing.setValidForEnd(patch.getValidForEnd());
        if (patch.getParentCategoryId() != null) {
            existing.setParentCategoryId(patch.getParentCategoryId());
            existing.setRoot(patch.getParentCategoryId().isEmpty());
        }
        if (patch.getSubCategoryIds() != null) existing.setSubCategoryIds(patch.getSubCategoryIds());
        if (patch.getProductOfferingIds() != null) existing.setProductOfferingIds(patch.getProductOfferingIds());
        if (patch.getLastModifiedBy() != null) existing.setLastModifiedBy(patch.getLastModifiedBy());

        OffsetDateTime now = OffsetDateTime.now();
        existing.setLastUpdate(now);
        existing.setLastModifiedAt(now);

        Category saved = repository.save(existing);
        eventPublisher.publish(CategoryEvent.attributeValueChange(saved.getId(), saved.getName(),
                null, saved.getLastModifiedBy()));
        return saved;
    }

    public void delete(String id) {
        Category existing = findById(id);
        repository.deleteById(id);
        eventPublisher.publish(CategoryEvent.delete(existing.getId(), existing.getName(),
                existing.getLastModifiedBy()));
    }

    public Category transitionLifecycle(String id, LifecycleStatus targetStatus) {
        Category existing = findById(id);
        LifecycleStatus currentStatus = LifecycleStatus.fromTmfValue(existing.getLifecycleStatus());

        if (!currentStatus.canTransitionTo(targetStatus)) {
            throw new RuntimeException("Invalid lifecycle transition from " + currentStatus.getTmfValue()
                    + " to " + targetStatus.getTmfValue() + " for Category " + id);
        }

        String previousStatus = existing.getLifecycleStatus();
        existing.setLifecycleStatus(targetStatus.getTmfValue());
        OffsetDateTime now = OffsetDateTime.now();
        existing.setLastUpdate(now);
        existing.setLastModifiedAt(now);

        Category saved = repository.save(existing);
        eventPublisher.publish(CategoryEvent.stateChange(saved.getId(), saved.getName(),
                previousStatus, targetStatus.getTmfValue(), saved.getLastModifiedBy()));
        return saved;
    }
}
