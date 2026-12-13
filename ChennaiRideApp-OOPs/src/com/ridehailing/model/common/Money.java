package com.ridehailing.model.common;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/** Immutable amount of Indian Rupees: 2 decimals, HALF_UP, never negative. */
public final class Money implements Comparable<Money> {
    public static final Money ZERO = new Money(BigDecimal.ZERO);

    private final BigDecimal amount;

    private Money(BigDecimal raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Money amount is required");
        }
        BigDecimal scaled = raw.setScale(2, RoundingMode.HALF_UP);
        if (scaled.signum() < 0) {
            throw new IllegalArgumentException("Money cannot be negative: " + scaled.toPlainString());
        }
        this.amount = scaled;
    }

    // ---- overloaded static factories ----
    public static Money of(long rupees) {
        return new Money(BigDecimal.valueOf(rupees));
    }

    public static Money of(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Money text is required");
        }
        try {
            return new Money(new BigDecimal(text.trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Not a valid amount: " + text);
        }
    }

    public static Money of(BigDecimal value) {
        return new Money(value);
    }

    // ---- arithmetic: always returns a NEW Money ----
    public Money plus(Money other) {
        return new Money(amount.add(other.amount));
    }

    public Money minus(Money other) {
        return new Money(amount.subtract(other.amount)); // negative -> IllegalArgumentException
    }

    public Money times(double factor) {
        return new Money(amount.multiply(BigDecimal.valueOf(factor)));
    }

    public Money times(BigDecimal factor) {
        return new Money(amount.multiply(factor));
    }

    /** percent(20) = 20% of this amount (exact, then HALF_UP to 2 decimals). */
    public Money percent(int percent) {
        return new Money(amount.multiply(BigDecimal.valueOf(percent)).movePointLeft(2));
    }

    // ---- comparisons ----
    public boolean isGreaterThan(Money other) {
        return amount.compareTo(other.amount) > 0;
    }

    public boolean isLessThan(Money other) {
        return amount.compareTo(other.amount) < 0;
    }

    public boolean isZero() {
        return amount.signum() == 0;
    }

    public Money max(Money other) {
        return isLessThan(other) ? other : this;
    }

    public Money min(Money other) {
        return isGreaterThan(other) ? other : this;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    @Override
    public int compareTo(Money other) {
        return amount.compareTo(other.amount);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Money)) return false;
        return amount.equals(((Money) o).amount);
    }

    @Override
    public int hashCode() {
        return amount.hashCode();
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "\u20B9%,.2f", amount);
    }
}
