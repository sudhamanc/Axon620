package com.axon.catalog.domain.model.specification;

import com.axon.catalog.domain.model.common.TimePeriod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Value object representing a characteristic specification within a product specification.
 * Defines the shape (name, type, cardinality, allowed values) of a product characteristic.
 *
 * <p>Semantic metadata: Describes the configurable parameters of a product.
 * MCP/AI agents use characteristic specifications to generate configuration forms,
 * validate product orders, and recommend compatible characteristic combinations.</p>
 */
public final class CharacteristicSpecification implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "Characteristic name must not be blank")
    private final String name;

    private final String description;

    /** Data type of the characteristic value (e.g., "string", "integer", "boolean"). */
    @NotBlank(message = "Value type must not be blank")
    private final String valueType;

    /** Whether this characteristic can be configured by the customer. */
    private final boolean configurable;

    /** Minimum number of values that must be provided. */
    @Min(value = 0, message = "Min cardinality must be non-negative")
    private final int minCardinality;

    /** Maximum number of values that can be provided. */
    @Min(value = 0, message = "Max cardinality must be non-negative")
    private final int maxCardinality;

    /** Whether values must be unique within a multi-valued characteristic. */
    private final boolean isUnique;

    @Valid
    private final List<CharacteristicValueSpecification> characteristicValues;

    @Valid
    private final TimePeriod validFor;

    private CharacteristicSpecification(Builder builder) {
        this.name = builder.name;
        this.description = builder.description;
        this.valueType = builder.valueType;
        this.configurable = builder.configurable;
        this.minCardinality = builder.minCardinality;
        this.maxCardinality = builder.maxCardinality;
        this.isUnique = builder.isUnique;
        this.characteristicValues = builder.characteristicValues != null
                ? Collections.unmodifiableList(new ArrayList<>(builder.characteristicValues))
                : Collections.emptyList();
        this.validFor = builder.validFor;
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Returns true if this characteristic is mandatory (minCardinality >= 1).
     */
    public boolean isMandatory() {
        return minCardinality >= 1;
    }

    /**
     * Returns true if this characteristic accepts multiple values.
     */
    public boolean isMultiValued() {
        return maxCardinality > 1 || maxCardinality == 0; // 0 = unbounded
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getValueType() { return valueType; }
    public boolean isConfigurable() { return configurable; }
    public int getMinCardinality() { return minCardinality; }
    public int getMaxCardinality() { return maxCardinality; }
    public boolean isUnique() { return isUnique; }
    public List<CharacteristicValueSpecification> getCharacteristicValues() { return characteristicValues; }
    public TimePeriod getValidFor() { return validFor; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CharacteristicSpecification that = (CharacteristicSpecification) o;
        return name.equals(that.name) && valueType.equals(that.valueType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, valueType);
    }

    @Override
    public String toString() {
        return "CharacteristicSpecification{name='" + name + "', valueType='" + valueType
                + "', configurable=" + configurable + ", cardinality=[" + minCardinality + ".." + maxCardinality + "]}";
    }

    public static final class Builder {
        private String name;
        private String description;
        private String valueType;
        private boolean configurable;
        private int minCardinality = 0;
        private int maxCardinality = 1;
        private boolean isUnique;
        private List<CharacteristicValueSpecification> characteristicValues;
        private TimePeriod validFor;

        private Builder() {}

        public Builder name(String name) { this.name = name; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder valueType(String valueType) { this.valueType = valueType; return this; }
        public Builder configurable(boolean configurable) { this.configurable = configurable; return this; }
        public Builder minCardinality(int minCardinality) { this.minCardinality = minCardinality; return this; }
        public Builder maxCardinality(int maxCardinality) { this.maxCardinality = maxCardinality; return this; }
        public Builder isUnique(boolean isUnique) { this.isUnique = isUnique; return this; }
        public Builder characteristicValues(List<CharacteristicValueSpecification> values) { this.characteristicValues = values; return this; }
        public Builder validFor(TimePeriod validFor) { this.validFor = validFor; return this; }

        public CharacteristicSpecification build() {
            return new CharacteristicSpecification(this);
        }
    }
}
