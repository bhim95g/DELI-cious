package com.pluralsight;

import java.math.BigDecimal;

public class Chips {
    public static final BigDecimal PRICE = new BigDecimal("1.50");

    private final String flavor;

    public Chips(String flavor) {
        this.flavor = Menu.match(Menu.chipFlavors(), flavor)
                .orElseThrow(() -> new IllegalArgumentException("Not on the menu: " + flavor));
    }

    public String getFlavor() { return flavor; }
    public BigDecimal getPrice() { return PRICE; }

    @Override
    public String toString() {
        return flavor + " chips - " + Money.format(getPrice());
    }
}
