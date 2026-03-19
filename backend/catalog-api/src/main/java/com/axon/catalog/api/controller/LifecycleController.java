package com.axon.catalog.api.controller;

import com.axon.catalog.application.service.ProductCatalogService;
import com.axon.catalog.application.service.CategoryService;
import com.axon.catalog.application.service.ProductOfferingService;
import com.axon.catalog.application.service.ProductSpecificationService;
import com.axon.catalog.application.service.ProductOfferingPriceService;
import com.axon.catalog.domain.model.LifecycleStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/tmf-api/productCatalogManagement/v4/lifecycle")
@CrossOrigin
public class LifecycleController {

    private final ProductCatalogService productCatalogService;
    private final CategoryService categoryService;
    private final ProductOfferingService productOfferingService;
    private final ProductSpecificationService productSpecificationService;
    private final ProductOfferingPriceService productOfferingPriceService;

    public LifecycleController(
            ProductCatalogService productCatalogService,
            CategoryService categoryService,
            ProductOfferingService productOfferingService,
            ProductSpecificationService productSpecificationService,
            ProductOfferingPriceService productOfferingPriceService) {
        this.productCatalogService = productCatalogService;
        this.categoryService = categoryService;
        this.productOfferingService = productOfferingService;
        this.productSpecificationService = productSpecificationService;
        this.productOfferingPriceService = productOfferingPriceService;
    }

    /**
     * Generic lifecycle transition endpoint.
     * Request body should contain:
     * - entityType: one of "catalog", "category", "productOffering", "productSpecification", "productOfferingPrice"
     * - entityId: the ID of the entity
     * - targetStatus: the target lifecycle status
     */
    @PostMapping("/transition")
    public ResponseEntity<Object> transitionLifecycle(@RequestBody Map<String, String> body) {
        String entityType = body.get("entityType");
        String entityId = body.get("entityId");
        String targetStatus = body.get("targetStatus");

        if (entityType == null || entityId == null || targetStatus == null) {
            throw new IllegalArgumentException("entityType, entityId, and targetStatus are required");
        }

        LifecycleStatus parsedStatus = LifecycleStatus.fromTmfValue(targetStatus);

        Object result;
        switch (entityType) {
            case "catalog":
                result = productCatalogService.transitionLifecycle(entityId, parsedStatus);
                break;
            case "category":
                result = categoryService.transitionLifecycle(entityId, parsedStatus);
                break;
            case "productOffering":
                result = productOfferingService.transitionLifecycle(entityId, parsedStatus);
                break;
            case "productSpecification":
                result = productSpecificationService.transitionLifecycle(entityId, parsedStatus);
                break;
            case "productOfferingPrice":
                result = productOfferingPriceService.transitionLifecycle(entityId, parsedStatus);
                break;
            default:
                throw new IllegalArgumentException("Unknown entityType: " + entityType);
        }

        return ResponseEntity.ok(result);
    }
}
