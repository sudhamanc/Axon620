package com.axon.catalog.api.controller;

import com.axon.catalog.application.service.ProductOfferingPriceService;
import com.axon.catalog.domain.model.LifecycleStatus;
import com.axon.catalog.domain.model.ProductOfferingPrice;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tmf-api/productCatalogManagement/v4/productOfferingPrice")
@CrossOrigin
public class ProductOfferingPriceController {

    private final ProductOfferingPriceService productOfferingPriceService;

    public ProductOfferingPriceController(ProductOfferingPriceService productOfferingPriceService) {
        this.productOfferingPriceService = productOfferingPriceService;
    }

    @GetMapping
    public ResponseEntity<List<ProductOfferingPrice>> findAll() {
        List<ProductOfferingPrice> prices = productOfferingPriceService.findAll();
        return ResponseEntity.ok(prices);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductOfferingPrice> findById(@PathVariable String id) {
        ProductOfferingPrice price = productOfferingPriceService.findById(id);
        return ResponseEntity.ok(price);
    }

    @PostMapping
    public ResponseEntity<ProductOfferingPrice> create(@RequestBody ProductOfferingPrice price) {
        ProductOfferingPrice created = productOfferingPriceService.create(price);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProductOfferingPrice> update(@PathVariable String id, @RequestBody ProductOfferingPrice price) {
        ProductOfferingPrice updated = productOfferingPriceService.update(id, price);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        productOfferingPriceService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/lifecycleStatus")
    public ResponseEntity<ProductOfferingPrice> transitionLifecycle(
            @PathVariable String id,
            @RequestBody Map<String, String> body) {
        LifecycleStatus targetStatus = LifecycleStatus.fromTmfValue(body.get("targetStatus"));
        ProductOfferingPrice updated = productOfferingPriceService.transitionLifecycle(id, targetStatus);
        return ResponseEntity.ok(updated);
    }
}
