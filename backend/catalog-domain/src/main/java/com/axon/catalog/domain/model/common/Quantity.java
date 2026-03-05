package com.axon.catalog.domain.model.common;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Value object representing a quantity with a unit of measure.
 *
 * <p>Semantic metadata: Used in TMF 620 for usage-based pricing thresholds,
 * bundled offering cardinality, and specification constraints. MCP/AI agents
 * can interpret units to normalize comparisons across offerings.</p>
 */
public final class Quantity implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "Quantity amount must not be null")
    private final BigDecimal amount;

    @NotBlank(message = "Quantity units must not be blank")
    private final String units;

    private Quantity(BigDecimal amount, String units) {
        this.amount = Objects.requireNonNull(amount, "Quantity amount must not be null");
        this.units = Objects.requireNonNull(units, "Quantity units must not be null");
        if (units.isBlank()) {
            throw new IllegalArgumentException("Quantity units must not be blank");
        }
    }

    public static Quantity of(BigDecimal amount, String units) {
        return new Quantity(amount, units);
    }

    public static Quantity of(double amount, String units) {
        return new Quantity(BigDecimal.valueOf(amount), units);
    }

    public static Quantity of(int amount, String units) {
        return new Quantity(BigDecimal.valueOf(amount), units);
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getUnits() {
        return units;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Quantity quantity = (Quantity) o;
        return amount.compareTo(quantity.amount) == 0 && units.equals(quantity.units);
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount.stripTrailingZeros(), units);
    }

    @Override
    public String toString() {
        return amount.toPlainString() + " " + units;
    }
}
