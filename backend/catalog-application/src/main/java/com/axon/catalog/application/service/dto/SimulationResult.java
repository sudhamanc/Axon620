package com.axon.catalog.application.service.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Result DTO for price simulation.
 *
 * @param lineItems     individual line items for each offering
 * @param subtotal      sum of all effective amounts before tax
 * @param totalDiscount total discount applied across all line items
 * @param totalTax      total tax across all line items
 * @param grandTotal    final total including tax
 * @param currency      the currency used for the simulation
 * @param warnings      any warnings encountered during simulation
 */
public record SimulationResult(
        List<LineItem> lineItems,
        BigDecimal subtotal,
        BigDecimal totalDiscount,
        BigDecimal totalTax,
        BigDecimal grandTotal,
        String currency,
        List<String> warnings
) {
    /**
     * A single line item in the price simulation result.
     *
     * @param offeringId      the product offering id
     * @param offeringName    the product offering name
     * @param quantity        the quantity requested
     * @param baseAmount      the base price amount per unit
     * @param currency        the currency of the price
     * @param effectiveAmount the effective amount after alterations (per unit * quantity)
     */
    public record LineItem(
            String offeringId,
            String offeringName,
            int quantity,
            BigDecimal baseAmount,
            String currency,
            BigDecimal effectiveAmount
    ) {
    }
}
