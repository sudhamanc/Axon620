package com.axon.catalog.domain.model.specification;

import java.io.Serializable;
import java.util.Objects;

/**
 * Value object representing a possible value for a characteristic specification.
 * Supports discrete values, default marking, and range definitions.
 *
 * <p>Semantic metadata: Defines the allowed value space for product characteristics.
 * MCP/AI agents use these to validate configuration choices, present value pickers,
 * and compute compatibility between specifications.</p>
 */
public final class CharacteristicValueSpecification implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Data type of the value (e.g., "string", "integer", "boolean"). */
    private final String valueType;

    /** The actual value (stored as Object for polymorphic type support). */
    private final Object value;

    /** Unit of measure for numeric values (e.g., "GB", "Mbps"). */
    private final String unitOfMeasure;

    /** Whether this is the default value when no selection is made. */
    private final boolean isDefault;

    /** Interval type for range values (e.g., "open", "closed"). */
    private final String rangeInterval;

    /** Lower bound of a range value. */
    private final Object valueFrom;

    /** Upper bound of a range value. */
    private final Object valueTo;

    private CharacteristicValueSpecification(Builder builder) {
        this.valueType = builder.valueType;
        this.value = builder.value;
        this.unitOfMeasure = builder.unitOfMeasure;
        this.isDefault = builder.isDefault;
        this.rangeInterval = builder.rangeInterval;
        this.valueFrom = builder.valueFrom;
        this.valueTo = builder.valueTo;
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Returns true if this specification defines a range rather than a discrete value.
     */
    public boolean isRange() {
        return valueFrom != null || valueTo != null;
    }

    public String getValueType() { return valueType; }
    public Object getValue() { return value; }
    public String getUnitOfMeasure() { return unitOfMeasure; }
    public boolean isDefault() { return isDefault; }
    public String getRangeInterval() { return rangeInterval; }
    public Object getValueFrom() { return valueFrom; }
    public Object getValueTo() { return valueTo; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CharacteristicValueSpecification that = (CharacteristicValueSpecification) o;
        return Objects.equals(valueType, that.valueType)
                && Objects.equals(value, that.value)
                && Objects.equals(unitOfMeasure, that.unitOfMeasure)
                && Objects.equals(valueFrom, that.valueFrom)
                && Objects.equals(valueTo, that.valueTo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(valueType, value, unitOfMeasure, valueFrom, valueTo);
    }

    @Override
    public String toString() {
        if (isRange()) {
            return "CharacteristicValueSpec{range=" + valueFrom + ".." + valueTo
                    + (unitOfMeasure != null ? " " + unitOfMeasure : "") + "}";
        }
        return "CharacteristicValueSpec{value=" + value
                + (unitOfMeasure != null ? " " + unitOfMeasure : "")
                + (isDefault ? " (default)" : "") + "}";
    }

    public static final class Builder {
        private String valueType;
        private Object value;
        private String unitOfMeasure;
        private boolean isDefault;
        private String rangeInterval;
        private Object valueFrom;
        private Object valueTo;

        private Builder() {}

        public Builder valueType(String valueType) { this.valueType = valueType; return this; }
        public Builder value(Object value) { this.value = value; return this; }
        public Builder unitOfMeasure(String unitOfMeasure) { this.unitOfMeasure = unitOfMeasure; return this; }
        public Builder isDefault(boolean isDefault) { this.isDefault = isDefault; return this; }
        public Builder rangeInterval(String rangeInterval) { this.rangeInterval = rangeInterval; return this; }
        public Builder valueFrom(Object valueFrom) { this.valueFrom = valueFrom; return this; }
        public Builder valueTo(Object valueTo) { this.valueTo = valueTo; return this; }

        public CharacteristicValueSpecification build() {
            return new CharacteristicValueSpecification(this);
        }
    }
}
