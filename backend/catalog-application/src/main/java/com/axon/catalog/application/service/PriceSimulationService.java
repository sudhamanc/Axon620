package com.axon.catalog.application.service;

import com.axon.catalog.application.service.dto.SimulationRequest;
import com.axon.catalog.application.service.dto.SimulationResult;
import com.axon.catalog.application.service.dto.SimulationResult.LineItem;
import com.axon.catalog.domain.model.ProductOffering;
import com.axon.catalog.domain.model.ProductOfferingPrice;
import com.axon.catalog.domain.model.ProductOfferingPrice.PriceAlteration;
import com.axon.catalog.domain.model.ProductOfferingPrice.TaxItem;
import com.axon.catalog.domain.port.out.ProductOfferingPriceRepository;
import com.axon.catalog.domain.port.out.ProductOfferingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class PriceSimulationService {

    private final ProductOfferingRepository offeringRepository;
    private final ProductOfferingPriceRepository priceRepository;

    public PriceSimulationService(ProductOfferingRepository offeringRepository,
                                   ProductOfferingPriceRepository priceRepository) {
        this.offeringRepository = offeringRepository;
        this.priceRepository = priceRepository;
    }

    /**
     * Simulates the total price for a set of product offerings with given quantities.
     * Applies price alterations (discounts/surcharges) sorted by priority and tax items.
     */
    public SimulationResult simulate(SimulationRequest request) {
        List<LineItem> lineItems = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal totalDiscount = BigDecimal.ZERO;
        BigDecimal totalTax = BigDecimal.ZERO;
        String resultCurrency = null;

        for (String offeringId : request.offeringIds()) {
            int quantity = request.quantities() != null
                    ? request.quantities().getOrDefault(offeringId, 1)
                    : 1;

            Optional<ProductOffering> offeringOpt = offeringRepository.findById(offeringId);
            if (offeringOpt.isEmpty()) {
                warnings.add("Product offering '" + offeringId + "' not found; skipping.");
                continue;
            }
            ProductOffering offering = offeringOpt.get();

            List<ProductOfferingPrice> prices = priceRepository.findByProductOfferingId(offeringId);
            if (prices.isEmpty()) {
                warnings.add("No prices found for offering '" + offeringId + "' (" + offering.getName() + "); skipping.");
                continue;
            }

            // Filter to active/valid prices
            OffsetDateTime now = OffsetDateTime.now();
            List<ProductOfferingPrice> activePrices = prices.stream()
                    .filter(p -> isCurrentlyValid(p, now))
                    .collect(Collectors.toList());

            if (activePrices.isEmpty()) {
                warnings.add("No currently valid prices for offering '" + offeringId + "' (" + offering.getName() + "); using first available price.");
                activePrices = List.of(prices.get(0));
            }

            for (ProductOfferingPrice price : activePrices) {
                BigDecimal baseAmount = price.getAmount() != null ? price.getAmount() : BigDecimal.ZERO;
                String currency = price.getCurrency() != null ? price.getCurrency() : "USD";

                if (resultCurrency == null) {
                    resultCurrency = currency;
                } else if (!resultCurrency.equals(currency)) {
                    warnings.add("Mixed currencies detected: expected '" + resultCurrency
                            + "' but offering '" + offeringId + "' has price in '" + currency + "'.");
                }

                // Apply price alterations sorted by priority
                BigDecimal effectiveUnitAmount = applyAlterations(baseAmount, price.getPriceAlterations(), now);
                BigDecimal lineDiscount = baseAmount.subtract(effectiveUnitAmount);
                if (lineDiscount.compareTo(BigDecimal.ZERO) > 0) {
                    totalDiscount = totalDiscount.add(lineDiscount.multiply(BigDecimal.valueOf(quantity)));
                }

                BigDecimal effectiveAmount = effectiveUnitAmount.multiply(BigDecimal.valueOf(quantity));

                // Apply tax items
                BigDecimal lineTax = applyTaxes(effectiveAmount, price.getTaxItems());
                totalTax = totalTax.add(lineTax);

                subtotal = subtotal.add(effectiveAmount);

                lineItems.add(new LineItem(
                        offeringId,
                        offering.getName(),
                        quantity,
                        baseAmount,
                        currency,
                        effectiveAmount
                ));
            }
        }

        if (resultCurrency == null) {
            resultCurrency = "USD";
        }

        BigDecimal grandTotal = subtotal.add(totalTax);

        return new SimulationResult(
                lineItems,
                subtotal.setScale(2, RoundingMode.HALF_UP),
                totalDiscount.setScale(2, RoundingMode.HALF_UP),
                totalTax.setScale(2, RoundingMode.HALF_UP),
                grandTotal.setScale(2, RoundingMode.HALF_UP),
                resultCurrency,
                warnings
        );
    }

    /**
     * Checks whether a price is currently valid based on its validity period and lifecycle status.
     */
    private boolean isCurrentlyValid(ProductOfferingPrice price, OffsetDateTime now) {
        boolean statusValid = price.getLifecycleStatus() == null
                || "Active".equalsIgnoreCase(price.getLifecycleStatus())
                || "Launched".equalsIgnoreCase(price.getLifecycleStatus());

        boolean temporallyValid = true;
        if (price.getValidForStart() != null && now.isBefore(price.getValidForStart())) {
            temporallyValid = false;
        }
        if (price.getValidForEnd() != null && now.isAfter(price.getValidForEnd())) {
            temporallyValid = false;
        }

        return statusValid && temporallyValid;
    }

    /**
     * Applies price alterations (discounts and surcharges) to the base amount,
     * sorted by priority (lower number = higher priority, applied first).
     * Supports both fixed-amount and percentage-based alterations.
     */
    private BigDecimal applyAlterations(BigDecimal baseAmount, List<PriceAlteration> alterations,
                                         OffsetDateTime now) {
        if (alterations == null || alterations.isEmpty()) {
            return baseAmount;
        }

        // Sort by priority ascending (lower number = applied first)
        List<PriceAlteration> sorted = alterations.stream()
                .filter(a -> isAlterationValid(a, now))
                .sorted(Comparator.comparingInt(PriceAlteration::getPriority))
                .collect(Collectors.toList());

        BigDecimal currentAmount = baseAmount;

        for (PriceAlteration alteration : sorted) {
            BigDecimal adjustmentAmount = calculateAdjustment(currentAmount, alteration);

            String type = alteration.getAlterationType() != null
                    ? alteration.getAlterationType().toLowerCase()
                    : "discount";

            switch (type) {
                case "discount", "allowance" -> currentAmount = currentAmount.subtract(adjustmentAmount);
                case "surcharge", "penalty" -> currentAmount = currentAmount.add(adjustmentAmount);
                default -> currentAmount = currentAmount.subtract(adjustmentAmount);
            }

            // Floor at zero -- price should not go negative from discounts
            if (currentAmount.compareTo(BigDecimal.ZERO) < 0) {
                currentAmount = BigDecimal.ZERO;
            }
        }

        return currentAmount;
    }

    /**
     * Calculates the monetary adjustment for an alteration, supporting both
     * percentage-based and fixed-amount alterations.
     */
    private BigDecimal calculateAdjustment(BigDecimal currentAmount, PriceAlteration alteration) {
        if (alteration.getPercentage() != null && alteration.getPercentage().compareTo(BigDecimal.ZERO) != 0) {
            return currentAmount.multiply(alteration.getPercentage())
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        }
        if (alteration.getAmount() != null) {
            return alteration.getAmount();
        }
        return BigDecimal.ZERO;
    }

    /**
     * Checks whether a price alteration is within its valid date range.
     */
    private boolean isAlterationValid(PriceAlteration alteration, OffsetDateTime now) {
        if (alteration.getValidForStart() != null && now.isBefore(alteration.getValidForStart())) {
            return false;
        }
        if (alteration.getValidForEnd() != null && now.isAfter(alteration.getValidForEnd())) {
            return false;
        }
        return true;
    }

    /**
     * Applies tax items to the effective amount.
     * Supports both fixed taxAmount and percentage-based taxRate.
     */
    private BigDecimal applyTaxes(BigDecimal effectiveAmount, List<TaxItem> taxItems) {
        if (taxItems == null || taxItems.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalTax = BigDecimal.ZERO;
        for (TaxItem taxItem : taxItems) {
            if (taxItem.getTaxAmount() != null && taxItem.getTaxAmount().compareTo(BigDecimal.ZERO) != 0) {
                totalTax = totalTax.add(taxItem.getTaxAmount());
            } else if (taxItem.getTaxRate() != null && taxItem.getTaxRate().compareTo(BigDecimal.ZERO) != 0) {
                BigDecimal taxAmount = effectiveAmount.multiply(taxItem.getTaxRate())
                        .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
                totalTax = totalTax.add(taxAmount);
            }
        }
        return totalTax;
    }
}
