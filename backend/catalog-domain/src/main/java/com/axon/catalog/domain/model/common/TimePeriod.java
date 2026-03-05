package com.axon.catalog.domain.model.common;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Value object representing a TMF 620 ValidFor time period.
 * Defines the window during which a catalog entity is considered valid.
 *
 * <p>Semantic metadata: Enables MCP/AI agents to filter catalog resources by temporal
 * validity, supporting lifecycle-aware queries and expiration detection.</p>
 */
public final class TimePeriod implements Serializable {

    private static final long serialVersionUID = 1L;

    private final OffsetDateTime startDateTime;
    private final OffsetDateTime endDateTime;

    private TimePeriod(OffsetDateTime startDateTime, OffsetDateTime endDateTime) {
        if (startDateTime != null && endDateTime != null && endDateTime.isBefore(startDateTime)) {
            throw new IllegalArgumentException("endDateTime must not be before startDateTime");
        }
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
    }

    public static TimePeriod of(OffsetDateTime startDateTime, OffsetDateTime endDateTime) {
        return new TimePeriod(startDateTime, endDateTime);
    }

    public static TimePeriod startingFrom(OffsetDateTime startDateTime) {
        return new TimePeriod(startDateTime, null);
    }

    public static TimePeriod endingAt(OffsetDateTime endDateTime) {
        return new TimePeriod(null, endDateTime);
    }

    public static TimePeriod indefinite() {
        return new TimePeriod(null, null);
    }

    /**
     * Returns true if the given instant falls within this time period.
     */
    public boolean contains(OffsetDateTime instant) {
        if (instant == null) return false;
        boolean afterStart = (startDateTime == null) || !instant.isBefore(startDateTime);
        boolean beforeEnd = (endDateTime == null) || !instant.isAfter(endDateTime);
        return afterStart && beforeEnd;
    }

    /**
     * Returns true if this time period is currently active.
     */
    public boolean isCurrentlyValid() {
        return contains(OffsetDateTime.now());
    }

    public OffsetDateTime getStartDateTime() {
        return startDateTime;
    }

    public OffsetDateTime getEndDateTime() {
        return endDateTime;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TimePeriod that = (TimePeriod) o;
        return Objects.equals(startDateTime, that.startDateTime)
                && Objects.equals(endDateTime, that.endDateTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(startDateTime, endDateTime);
    }

    @Override
    public String toString() {
        return "TimePeriod{start=" + startDateTime + ", end=" + endDateTime + "}";
    }
}
