package com.pluralsight.models;

import java.math.BigDecimal;
import java.util.Objects;

/** A sandwich size and every price that depends on it. Loaded from the sandwich_sizes table. */
public record SandwichSize(int inches,
                           BigDecimal basePrice,
                           BigDecimal meatPrice,
                           BigDecimal extraMeatPrice,
                           BigDecimal cheesePrice,
                           BigDecimal extraCheesePrice) {

    public SandwichSize {
        if (inches <= 0) throw new IllegalArgumentException("Size must be positive");
        Objects.requireNonNull(basePrice, "basePrice");
        Objects.requireNonNull(meatPrice, "meatPrice");
        Objects.requireNonNull(extraMeatPrice, "extraMeatPrice");
        Objects.requireNonNull(cheesePrice, "cheesePrice");
        Objects.requireNonNull(extraCheesePrice, "extraCheesePrice");
    }

    @Override
    public String toString() {
        return inches + "\"";
    }
}
