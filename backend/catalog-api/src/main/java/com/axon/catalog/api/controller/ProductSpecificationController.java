package com.axon.catalog.api.controller;

import com.axon.catalog.application.service.ProductSpecificationService;
import com.axon.catalog.domain.model.LifecycleStatus;
import com.axon.catalog.domain.model.ProductSpecification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tmf-api/productCatalogManagement/v4/productSpecification")
@CrossOrigin
public class ProductSpecificationController {

    private final ProductSpecificationService productSpecificationService;

    public ProductSpecificationController(ProductSpecificationService productSpecificationService) {
        this.productSpecificationService = productSpecificationService;
    }

    @GetMapping
    public ResponseEntity<List<ProductSpecification>> findAll() {
        List<ProductSpecification> specifications = productSpecificationService.findAll();
        return ResponseEntity.ok(specifications);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductSpecification> findById(@PathVariable String id) {
        ProductSpecification specification = productSpecificationService.findById(id);
        return ResponseEntity.ok(specification);
    }

    @PostMapping
    public ResponseEntity<ProductSpecification> create(@RequestBody ProductSpecification specification) {
        ProductSpecification created = productSpecificationService.create(specification);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProductSpecification> update(@PathVariable String id, @RequestBody ProductSpecification specification) {
        ProductSpecification updated = productSpecificationService.update(id, specification);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        productSpecificationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/lifecycleStatus")
    public ResponseEntity<ProductSpecification> transitionLifecycle(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {
        LifecycleStatus targetStatus = LifecycleStatus.fromTmfValue(body.get("targetStatus"));
        ProductSpecification updated = productSpecificationService.transitionLifecycle(id, targetStatus);
        return ResponseEntity.ok(updated);
    }
}
