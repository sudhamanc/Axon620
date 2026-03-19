package com.axon.catalog.api.controller;

import com.axon.catalog.application.service.ProductOfferingService;
import com.axon.catalog.domain.model.LifecycleStatus;
import com.axon.catalog.domain.model.ProductOffering;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tmf-api/productCatalogManagement/v4/productOffering")
@CrossOrigin
public class ProductOfferingController {

    private final ProductOfferingService productOfferingService;

    public ProductOfferingController(ProductOfferingService productOfferingService) {
        this.productOfferingService = productOfferingService;
    }

    @GetMapping
    public ResponseEntity<List<ProductOffering>> findAll() {
        List<ProductOffering> offerings = productOfferingService.findAll();
        return ResponseEntity.ok(offerings);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductOffering> findById(@PathVariable String id) {
        ProductOffering offering = productOfferingService.findById(id);
        return ResponseEntity.ok(offering);
    }

    @PostMapping
    public ResponseEntity<ProductOffering> create(@RequestBody ProductOffering offering) {
        ProductOffering created = productOfferingService.create(offering);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProductOffering> update(@PathVariable String id, @RequestBody ProductOffering offering) {
        ProductOffering updated = productOfferingService.update(id, offering);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        productOfferingService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/lifecycleStatus")
    public ResponseEntity<ProductOffering> transitionLifecycle(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {
        LifecycleStatus targetStatus = LifecycleStatus.fromTmfValue(body.get("targetStatus"));
        ProductOffering updated = productOfferingService.transitionLifecycle(id, targetStatus);
        return ResponseEntity.ok(updated);
    }
}
