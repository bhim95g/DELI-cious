package com.pluralsight;

import java.math.BigDecimal;

public enum DrinkSize {
    SMALL("2.00"), MEDIUM("2.50"), LARGE("3.00");

    private final BigDecimal price;

    DrinkSize(String price) {
        this.price = new BigDecimal(price);
    }

    public BigDecimal getPrice() { return price; }

    @Override
    public String toString() {
        return name().charAt(0) + name().substring(1).toLowerCase();
    }
}
