package com.pluralsight;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

/**
 * Sandwich sizes and every price that depends on size.
 * Keeping prices here (instead of if/else chains) means one place to change them.
 */
public enum SandwichSize {
    FOUR(4, "5.50", "1.00", "0.50", "0.75", "0.30"),
    EIGHT(8, "7.00", "2.00", "1.00", "1.50", "0.60"),
    TWELVE(12, "8.50", "3.00", "1.50", "2.25", "0.90");

    private final int inches;
    private final BigDecimal basePrice;
    private final BigDecimal meatPrice;
    private final BigDecimal extraMeatPrice;
    private final BigDecimal cheesePrice;
    private final BigDecimal extraCheesePrice;

    SandwichSize(int inches, String basePrice, String meatPrice, String extraMeatPrice,
                 String cheesePrice, String extraCheesePrice) {
        this.inches = inches;
        this.basePrice = new BigDecimal(basePrice);
        this.meatPrice = new BigDecimal(meatPrice);
        this.extraMeatPrice = new BigDecimal(extraMeatPrice);
        this.cheesePrice = new BigDecimal(cheesePrice);
        this.extraCheesePrice = new BigDecimal(extraCheesePrice);
    }

    public static Optional<SandwichSize> fromInches(int inches) {
        return Arrays.stream(values()).filter(s -> s.inches == inches).findFirst();
    }

    public int getInches() { return inches; }
    public BigDecimal getBasePrice() { return basePrice; }
    public BigDecimal getMeatPrice() { return meatPrice; }
    public BigDecimal getExtraMeatPrice() { return extraMeatPrice; }
    public BigDecimal getCheesePrice() { return cheesePrice; }
    public BigDecimal getExtraCheesePrice() { return extraCheesePrice; }

    @Override
    public String toString() {
        return inches + "\"";
    }
}
