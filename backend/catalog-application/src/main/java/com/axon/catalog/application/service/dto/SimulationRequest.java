package com.axon.catalog.application.service.dto;

import java.util.List;
import java.util.Map;

/**
 * Request DTO for price simulation.
 *
 * @param offeringIds list of product offering ids to include in the simulation
 * @param quantities  map of offering id to requested quantity
 */
public record SimulationRequest(
        List<String> offeringIds,
        Map<String, Integer> quantities
) {
}
