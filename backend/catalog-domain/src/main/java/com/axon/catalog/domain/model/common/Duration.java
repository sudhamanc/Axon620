package com.axon.catalog.domain.model.common;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.io.Serializable;
import java.util.Objects;

/**
 * Value object representing a duration with amount and time unit.
 *
 * <p>Semantic metadata: Used in TMF 620 for recurring charge periods,
 * product offering terms, and commitment durations. MCP/AI agents can
 * use this to calculate total contract costs and compare term lengths.</p>
 */
public final class Duration implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "Duration amount must not be null")
    @Positive(message = "Duration amount must be positive")
    private final int amount;

    @NotBlank(message = "Duration units must not be blank")
    private final String units;

    private Duration(int amount, String units) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Duration amount must be positive");
        }
        this.amount = amount;
        this.units = Objects.requireNonNull(units, "Duration units must not be null");
        if (units.isBlank()) {
            throw new IllegalArgumentException("Duration units must not be blank");
        }
    }

    public static Duration of(int amount, String units) {
        return new Duration(amount, units);
    }

    public static Duration days(int amount) {
        return new Duration(amount, "day");
    }

    public static Duration months(int amount) {
        return new Duration(amount, "month");
    }

    public static Duration years(int amount) {
        return new Duration(amount, "year");
    }

    public int getAmount() {
        return amount;
    }

    public String getUnits() {
        return units;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Duration duration = (Duration) o;
        return amount == duration.amount && units.equals(duration.units);
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount, units);
    }

    @Override
    public String toString() {
        return amount + " " + units + (amount != 1 ? "s" : "");
    }
}
