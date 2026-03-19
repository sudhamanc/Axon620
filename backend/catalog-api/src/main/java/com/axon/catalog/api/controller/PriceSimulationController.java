package com.axon.catalog.api.controller;

import com.axon.catalog.application.service.PriceSimulationService;
import com.axon.catalog.application.service.dto.SimulationRequest;
import com.axon.catalog.application.service.dto.SimulationResult;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tmf-api/productCatalogManagement/v4/simulate-price")
@CrossOrigin
public class PriceSimulationController {

    private final PriceSimulationService priceSimulationService;

    public PriceSimulationController(PriceSimulationService priceSimulationService) {
        this.priceSimulationService = priceSimulationService;
    }

    @PostMapping
    public ResponseEntity<SimulationResult> simulatePrice(@RequestBody SimulationRequest request) {
        SimulationResult result = priceSimulationService.simulate(request);
        return ResponseEntity.ok(result);
    }
}
