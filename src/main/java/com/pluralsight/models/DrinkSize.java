package com.pluralsight.models;

import java.math.BigDecimal;
import java.util.Objects;

/** A drink size and its price. Loaded from the drink_sizes table. */
public record DrinkSize(String name, BigDecimal price) {

    public DrinkSize {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(price, "price");
        name = Menu.normalize(name);
    }

    @Override
    public String toString() {
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }
}
