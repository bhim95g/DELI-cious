package com.pluralsight;

import java.math.BigDecimal;
import java.util.Objects;

public class Drink {
    private final DrinkSize size;
    private final String flavor;

    public Drink(DrinkSize size, String flavor) {
        this.size = Objects.requireNonNull(size, "size");
        this.flavor = Menu.match(Menu.drinkFlavors(), flavor)
                .orElseThrow(() -> new IllegalArgumentException("Not on the menu: " + flavor));
    }

    public DrinkSize getSize() { return size; }
    public String getFlavor() { return flavor; }
    public BigDecimal getPrice() { return size.getPrice(); }

    @Override
    public String toString() {
        return size + " " + flavor + " - " + Money.format(getPrice());
    }
}
