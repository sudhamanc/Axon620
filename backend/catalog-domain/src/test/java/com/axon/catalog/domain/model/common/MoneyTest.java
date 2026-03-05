package com.axon.catalog.domain.model.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Money value object")
class MoneyTest {

    @Nested
    @DisplayName("Factory methods")
    class FactoryMethods {

        @Test
        @DisplayName("of(BigDecimal, currency) creates Money with correct values")
        void ofBigDecimal() {
            Money money = Money.of(new BigDecimal("99.99"), "USD");
            assertThat(money.getValue()).isEqualByComparingTo(new BigDecimal("99.99"));
            assertThat(money.getCurrency()).isEqualTo("USD");
        }

        @Test
        @DisplayName("of(double, currency) creates Money with correct values")
        void ofDouble() {
            Money money = Money.of(49.95, "EUR");
            assertThat(money.getValue()).isEqualByComparingTo(new BigDecimal("49.95"));
            assertThat(money.getCurrency()).isEqualTo("EUR");
        }

        @Test
        @DisplayName("zero(currency) creates Money with zero value")
        void zero() {
            Money money = Money.zero("GBP");
            assertThat(money.getValue()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(money.getCurrency()).isEqualTo("GBP");
            assertThat(money.isZero()).isTrue();
        }

        @Test
        @DisplayName("null value throws NullPointerException")
        void nullValueThrows() {
            assertThatThrownBy(() -> Money.of((BigDecimal) null, "USD"))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("null currency throws NullPointerException")
        void nullCurrencyThrows() {
            assertThatThrownBy(() -> Money.of(BigDecimal.TEN, null))
                    .isInstanceOf(NullPointerException.class);
        }

        @Test
        @DisplayName("invalid currency code throws IllegalArgumentException")
        void invalidCurrencyCodeThrows() {
            assertThatThrownBy(() -> Money.of(BigDecimal.TEN, "INVALID"))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Arithmetic operations")
    class ArithmeticOperations {

        @Test
        @DisplayName("add returns correct sum")
        void add() {
            Money a = Money.of(10.00, "USD");
            Money b = Money.of(25.50, "USD");
            Money result = a.add(b);
            assertThat(result.getValue()).isEqualByComparingTo(new BigDecimal("35.50"));
            assertThat(result.getCurrency()).isEqualTo("USD");
        }

        @Test
        @DisplayName("subtract returns correct difference")
        void subtract() {
            Money a = Money.of(100.00, "USD");
            Money b = Money.of(30.25, "USD");
            Money result = a.subtract(b);
            assertThat(result.getValue()).isEqualByComparingTo(new BigDecimal("69.75"));
        }

        @Test
        @DisplayName("multiply by BigDecimal returns correct product")
        void multiplyByBigDecimal() {
            Money money = Money.of(10.00, "USD");
            Money result = money.multiply(new BigDecimal("3"));
            assertThat(result.getValue()).isEqualByComparingTo(new BigDecimal("30.00"));
        }

        @Test
        @DisplayName("multiply by int returns correct product")
        void multiplyByInt() {
            Money money = Money.of(15.00, "EUR");
            Money result = money.multiply(4);
            assertThat(result.getValue()).isEqualByComparingTo(new BigDecimal("60.00"));
        }

        @Test
        @DisplayName("negate returns negative of positive amount")
        void negatePositive() {
            Money money = Money.of(42.00, "USD");
            Money result = money.negate();
            assertThat(result.getValue()).isEqualByComparingTo(new BigDecimal("-42.00"));
            assertThat(result.isNegative()).isTrue();
        }

        @Test
        @DisplayName("negate returns positive of negative amount")
        void negateNegative() {
            Money money = Money.of(-15.00, "USD");
            Money result = money.negate();
            assertThat(result.isPositive()).isTrue();
        }
    }

    @Nested
    @DisplayName("Cross-currency operations")
    class CrossCurrency {

        @Test
        @DisplayName("add with different currency throws IllegalArgumentException")
        void addDifferentCurrency() {
            Money usd = Money.of(10.00, "USD");
            Money eur = Money.of(10.00, "EUR");
            assertThatThrownBy(() -> usd.add(eur))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("different currencies");
        }

        @Test
        @DisplayName("subtract with different currency throws IllegalArgumentException")
        void subtractDifferentCurrency() {
            Money usd = Money.of(10.00, "USD");
            Money gbp = Money.of(5.00, "GBP");
            assertThatThrownBy(() -> usd.subtract(gbp))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("different currencies");
        }

        @Test
        @DisplayName("compareTo with different currency throws IllegalArgumentException")
        void compareToDifferentCurrency() {
            Money usd = Money.of(10.00, "USD");
            Money eur = Money.of(10.00, "EUR");
            assertThatThrownBy(() -> usd.compareTo(eur))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Predicates")
    class Predicates {

        @Test
        @DisplayName("isPositive returns true for positive amount")
        void isPositive() {
            assertThat(Money.of(1.00, "USD").isPositive()).isTrue();
        }

        @Test
        @DisplayName("isPositive returns false for zero")
        void isPositiveZero() {
            assertThat(Money.zero("USD").isPositive()).isFalse();
        }

        @Test
        @DisplayName("isPositive returns false for negative")
        void isPositiveNegative() {
            assertThat(Money.of(-5.00, "USD").isPositive()).isFalse();
        }

        @Test
        @DisplayName("isZero returns true for zero amount")
        void isZero() {
            assertThat(Money.zero("USD").isZero()).isTrue();
        }

        @Test
        @DisplayName("isZero returns false for non-zero")
        void isZeroNonZero() {
            assertThat(Money.of(0.01, "USD").isZero()).isFalse();
        }

        @Test
        @DisplayName("isNegative returns true for negative amount")
        void isNegative() {
            assertThat(Money.of(-10.00, "USD").isNegative()).isTrue();
        }

        @Test
        @DisplayName("isNegative returns false for zero")
        void isNegativeZero() {
            assertThat(Money.zero("USD").isNegative()).isFalse();
        }
    }

    @Nested
    @DisplayName("Equality and hashing")
    class EqualityAndHashing {

        @Test
        @DisplayName("equal amounts with same currency are equal")
        void equalAmounts() {
            Money a = Money.of(new BigDecimal("10.00"), "USD");
            Money b = Money.of(new BigDecimal("10.00"), "USD");
            assertThat(a).isEqualTo(b);
            assertThat(a.hashCode()).isEqualTo(b.hashCode());
        }

        @Test
        @DisplayName("equal amounts with trailing zeros are equal")
        void equalAmountsTrailingZeros() {
            Money a = Money.of(new BigDecimal("10"), "USD");
            Money b = Money.of(new BigDecimal("10.00"), "USD");
            assertThat(a).isEqualTo(b);
        }

        @Test
        @DisplayName("different amounts are not equal")
        void differentAmounts() {
            Money a = Money.of(10.00, "USD");
            Money b = Money.of(20.00, "USD");
            assertThat(a).isNotEqualTo(b);
        }

        @Test
        @DisplayName("same amount different currency are not equal")
        void differentCurrency() {
            Money a = Money.of(10.00, "USD");
            Money b = Money.of(10.00, "EUR");
            assertThat(a).isNotEqualTo(b);
        }

        @Test
        @DisplayName("not equal to null")
        void notEqualToNull() {
            assertThat(Money.of(10.00, "USD")).isNotEqualTo(null);
        }

        @Test
        @DisplayName("not equal to different type")
        void notEqualToDifferentType() {
            assertThat(Money.of(10.00, "USD")).isNotEqualTo("10.00 USD");
        }
    }

    @Nested
    @DisplayName("Comparable")
    class ComparableTests {

        @Test
        @DisplayName("compareTo returns negative when less")
        void lessThan() {
            Money a = Money.of(5.00, "USD");
            Money b = Money.of(10.00, "USD");
            assertThat(a.compareTo(b)).isNegative();
        }

        @Test
        @DisplayName("compareTo returns zero when equal")
        void equalTo() {
            Money a = Money.of(10.00, "USD");
            Money b = Money.of(10.00, "USD");
            assertThat(a.compareTo(b)).isZero();
        }

        @Test
        @DisplayName("compareTo returns positive when greater")
        void greaterThan() {
            Money a = Money.of(20.00, "USD");
            Money b = Money.of(10.00, "USD");
            assertThat(a.compareTo(b)).isPositive();
        }
    }

    @Test
    @DisplayName("toString formats with 2 decimal places and currency")
    void toStringFormat() {
        Money money = Money.of(new BigDecimal("42"), "USD");
        assertThat(money.toString()).isEqualTo("42.00 USD");
    }
}
