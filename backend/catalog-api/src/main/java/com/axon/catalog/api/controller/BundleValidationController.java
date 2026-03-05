package com.axon.catalog.api.controller;

import com.axon.catalog.application.service.BundleValidationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/tmf-api/productCatalogManagement/v4/validate-bundle")
@CrossOrigin
public class BundleValidationController {

    private final BundleValidationService bundleValidationService;

    public BundleValidationController(BundleValidationService bundleValidationService) {
        this.bundleValidationService = bundleValidationService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> validateBundle(@RequestBody Map<String, String> body) {
        String bundleOfferingId = body.get("bundleOfferingId");
        Map<String, Object> result = bundleValidationService.validateBundle(bundleOfferingId);
        return ResponseEntity.ok(result);
    }
}
