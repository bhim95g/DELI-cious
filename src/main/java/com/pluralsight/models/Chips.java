package com.pluralsight.models;

import java.math.BigDecimal;
import java.util.Objects;

/** Use {@link Menu#chips} to create chips that are on the menu. */
public class Chips {
    private final String flavor;
    private final BigDecimal price;

    public Chips(String flavor, BigDecimal price) {
        this.flavor = Objects.requireNonNull(flavor, "flavor");
        this.price = Objects.requireNonNull(price, "price");
    }

    public String getFlavor() { return flavor; }
    public BigDecimal getPrice() { return price; }

    @Override
    public String toString() {
        return flavor + " chips - " + Money.format(getPrice());
    }
}
