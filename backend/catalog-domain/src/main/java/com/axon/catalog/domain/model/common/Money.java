package com.axon.catalog.domain.model.common;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

/**
 * Value object representing a monetary amount with currency.
 * Immutable and safe for use in pricing calculations.
 *
 * <p>Semantic metadata: Represents monetary values in TMF 620 pricing constructs.
 * MCP/AI agents can use this to perform price comparisons, currency conversions,
 * and total-cost-of-ownership calculations across product offerings.</p>
 */
public final class Money implements Serializable, Comparable<Money> {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "Monetary value must not be null")
    private final BigDecimal value;

    @NotBlank(message = "Currency code must not be blank")
    private final String currency;

    private Money(BigDecimal value, String currency) {
        this.value = Objects.requireNonNull(value, "Monetary value must not be null");
        this.currency = Objects.requireNonNull(currency, "Currency must not be null");
        // Validate currency code
        Currency.getInstance(currency);
    }

    public static Money of(BigDecimal value, String currency) {
        return new Money(value, currency);
    }

    public static Money of(double value, String currency) {
        return new Money(BigDecimal.valueOf(value), currency);
    }

    public static Money zero(String currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    public Money add(Money other) {
        assertSameCurrency(other);
        return new Money(this.value.add(other.value), this.currency);
    }

    public Money subtract(Money other) {
        assertSameCurrency(other);
        return new Money(this.value.subtract(other.value), this.currency);
    }

    public Money multiply(BigDecimal factor) {
        return new Money(this.value.multiply(factor), this.currency);
    }

    public Money multiply(int factor) {
        return multiply(BigDecimal.valueOf(factor));
    }

    public Money negate() {
        return new Money(this.value.negate(), this.currency);
    }

    public boolean isPositive() {
        return value.compareTo(BigDecimal.ZERO) > 0;
    }

    public boolean isZero() {
        return value.compareTo(BigDecimal.ZERO) == 0;
    }

    public boolean isNegative() {
        return value.compareTo(BigDecimal.ZERO) < 0;
    }

    public BigDecimal getValue() {
        return value;
    }

    public String getCurrency() {
        return currency;
    }

    private void assertSameCurrency(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                    "Cannot operate on different currencies: " + this.currency + " vs " + other.currency);
        }
    }

    @Override
    public int compareTo(Money other) {
        assertSameCurrency(other);
        return this.value.compareTo(other.value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Money money = (Money) o;
        return value.compareTo(money.value) == 0 && currency.equals(money.currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value.stripTrailingZeros(), currency);
    }

    @Override
    public String toString() {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString() + " " + currency;
    }
}
