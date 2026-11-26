package com.pluralsight.models;

import java.math.BigDecimal;
import java.util.Objects;

/** Use {@link Menu#drink} to create drinks that are on the menu. */
public class Drink {
    private final DrinkSize size;
    private final String flavor;

    public Drink(DrinkSize size, String flavor) {
        this.size = Objects.requireNonNull(size, "size");
        this.flavor = Objects.requireNonNull(flavor, "flavor");
    }

    public DrinkSize getSize() { return size; }
    public String getFlavor() { return flavor; }
    public BigDecimal getPrice() { return size.price(); }

    @Override
    public String toString() {
        return size + " " + flavor + " - " + Money.format(getPrice());
    }
}
