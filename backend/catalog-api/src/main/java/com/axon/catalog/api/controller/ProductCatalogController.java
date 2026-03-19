package com.axon.catalog.api.controller;

import com.axon.catalog.application.service.ProductCatalogService;
import com.axon.catalog.domain.model.LifecycleStatus;
import com.axon.catalog.domain.model.ProductCatalog;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tmf-api/productCatalogManagement/v4/catalog")
@CrossOrigin
public class ProductCatalogController {

    private final ProductCatalogService productCatalogService;

    public ProductCatalogController(ProductCatalogService productCatalogService) {
        this.productCatalogService = productCatalogService;
    }

    @GetMapping
    public ResponseEntity<List<ProductCatalog>> findAll() {
        List<ProductCatalog> catalogs = productCatalogService.findAll();
        return ResponseEntity.ok(catalogs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductCatalog> findById(@PathVariable String id) {
        ProductCatalog catalog = productCatalogService.findById(id);
        return ResponseEntity.ok(catalog);
    }

    @PostMapping
    public ResponseEntity<ProductCatalog> create(@RequestBody ProductCatalog catalog) {
        ProductCatalog created = productCatalogService.create(catalog);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProductCatalog> update(@PathVariable String id, @RequestBody ProductCatalog catalog) {
        ProductCatalog updated = productCatalogService.update(id, catalog);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        productCatalogService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/lifecycleStatus")
    public ResponseEntity<ProductCatalog> transitionLifecycle(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {
        LifecycleStatus targetStatus = LifecycleStatus.fromTmfValue(body.get("targetStatus"));
        ProductCatalog updated = productCatalogService.transitionLifecycle(id, targetStatus);
        return ResponseEntity.ok(updated);
    }
}
