package com.axon.catalog.application.service;

import com.axon.catalog.domain.model.LifecycleStatus;
import com.axon.catalog.domain.model.ProductOffering;
import com.axon.catalog.domain.model.ProductOffering.BundledProductOffering;
import com.axon.catalog.domain.port.out.ProductOfferingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class BundleValidationService {

    private final ProductOfferingRepository offeringRepository;

    public BundleValidationService(ProductOfferingRepository offeringRepository) {
        this.offeringRepository = offeringRepository;
    }

    /**
     * Validates a bundle by offering id and returns API-friendly response fields.
     */
    public Map<String, Object> validateBundle(String bundleOfferingId) {
        ProductOffering offering = offeringRepository.findById(bundleOfferingId)
                .orElseThrow(() -> new RuntimeException("ProductOffering not found with id: " + bundleOfferingId));

        List<String> errors = validate(offering);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("bundleOfferingId", bundleOfferingId);
        result.put("valid", errors.isEmpty());
        result.put("errors", errors);
        return result;
    }

    /**
     * Validates the full bundle composition of a product offering.
     * Checks existence, lifecycle status, circular references, and quantity constraints.
     *
     * @param offering the bundle offering to validate
     * @return list of validation error messages; empty if valid
     */
    public List<String> validate(ProductOffering offering) {
        List<String> errors = new ArrayList<>();

        if (!offering.isBundle()) {
            return errors;
        }

        List<BundledProductOffering> bundled = offering.getBundledProductOfferings();
        if (bundled == null || bundled.isEmpty()) {
            errors.add("Bundle offering '" + offering.getName() + "' must contain at least one bundled product offering.");
            return errors;
        }

        errors.addAll(validateBundledOfferingsExist(bundled));
        errors.addAll(validateBundledOfferingsStatus(bundled));
        errors.addAll(validateNoCircularReferences(offering.getId(), bundled));
        errors.addAll(validateQuantityConstraints(bundled));

        return errors;
    }

    /**
     * Checks that every bundled offering id refers to an existing product offering.
     */
    private List<String> validateBundledOfferingsExist(List<BundledProductOffering> bundled) {
        List<String> errors = new ArrayList<>();
        for (BundledProductOffering bpo : bundled) {
            if (!offeringRepository.existsById(bpo.getId())) {
                errors.add("Bundled product offering with id '" + bpo.getId() + "' does not exist.");
            }
        }
        return errors;
    }

    /**
     * Checks that every bundled offering is in ACTIVE or LAUNCHED lifecycle status.
     */
    private List<String> validateBundledOfferingsStatus(List<BundledProductOffering> bundled) {
        List<String> errors = new ArrayList<>();
        Set<String> allowedStatuses = Set.of(
                LifecycleStatus.ACTIVE.getTmfValue(),
                LifecycleStatus.LAUNCHED.getTmfValue()
        );

        for (BundledProductOffering bpo : bundled) {
            Optional<ProductOffering> offeringOpt = offeringRepository.findById(bpo.getId());
            if (offeringOpt.isPresent()) {
                ProductOffering child = offeringOpt.get();
                if (!allowedStatuses.contains(child.getLifecycleStatus())) {
                    errors.add("Bundled offering '" + bpo.getId() + "' (" + child.getName()
                            + ") has lifecycle status '" + child.getLifecycleStatus()
                            + "' but must be Active or Launched.");
                }
            }
        }
        return errors;
    }

    /**
     * Detects circular references in the bundle hierarchy by performing a
     * depth-first traversal starting from each bundled child.
     */
    private List<String> validateNoCircularReferences(String rootOfferingId,
                                                       List<BundledProductOffering> bundled) {
        List<String> errors = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        visited.add(rootOfferingId);

        for (BundledProductOffering bpo : bundled) {
            if (!detectCircular(bpo.getId(), rootOfferingId, new HashSet<>(visited))) {
                continue;
            }
            errors.add("Circular reference detected: bundled offering '" + bpo.getId()
                    + "' eventually references back to the parent bundle '" + rootOfferingId + "'.");
        }
        return errors;
    }

    /**
     * Recursively checks whether following the bundle tree from currentId
     * eventually leads back to rootOfferingId.
     */
    private boolean detectCircular(String currentId, String rootOfferingId, Set<String> visited) {
        if (currentId.equals(rootOfferingId)) {
            return true;
        }
        if (visited.contains(currentId)) {
            return false;
        }
        visited.add(currentId);

        Optional<ProductOffering> offeringOpt = offeringRepository.findById(currentId);
        if (offeringOpt.isEmpty()) {
            return false;
        }

        ProductOffering offering = offeringOpt.get();
        if (!offering.isBundle() || offering.getBundledProductOfferings() == null) {
            return false;
        }

        for (BundledProductOffering child : offering.getBundledProductOfferings()) {
            if (detectCircular(child.getId(), rootOfferingId, visited)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Validates that minQuantity and maxQuantity constraints are consistent:
     * minQuantity >= 0, maxQuantity >= minQuantity (when maxQuantity > 0).
     */
    private List<String> validateQuantityConstraints(List<BundledProductOffering> bundled) {
        List<String> errors = new ArrayList<>();
        for (BundledProductOffering bpo : bundled) {
            if (bpo.getMinQuantity() < 0) {
                errors.add("Bundled offering '" + bpo.getId()
                        + "' has invalid minQuantity: " + bpo.getMinQuantity() + " (must be >= 0).");
            }
            if (bpo.getMaxQuantity() > 0 && bpo.getMaxQuantity() < bpo.getMinQuantity()) {
                errors.add("Bundled offering '" + bpo.getId()
                        + "' has maxQuantity (" + bpo.getMaxQuantity()
                        + ") less than minQuantity (" + bpo.getMinQuantity() + ").");
            }
            if (bpo.isMandatory() && bpo.getMinQuantity() < 1) {
                errors.add("Bundled offering '" + bpo.getId()
                        + "' is marked mandatory but has minQuantity of " + bpo.getMinQuantity()
                        + " (must be >= 1 for mandatory items).");
            }
        }
        return errors;
    }
}
