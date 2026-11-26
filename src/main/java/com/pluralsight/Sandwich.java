package com.pluralsight;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Sandwich {
    private final SandwichSize size;
    private final BreadType bread;
    private final boolean toasted;
    private final List<Topping> toppings = new ArrayList<>();

    public Sandwich(SandwichSize size, BreadType bread, boolean toasted) {
        this.size = Objects.requireNonNull(size, "size");
        this.bread = Objects.requireNonNull(bread, "bread");
        this.toasted = toasted;
    }

    /**
     * Adds a topping. Adding the same topping again merges it:
     * premium toppings gain servings, a repeated regular topping is ignored.
     */
    public void addTopping(Topping topping) {
        for (Topping existing : toppings) {
            if (existing.getName().equals(topping.getName())) {
                if (topping.isPremium()) {
                    existing.addServings(topping.getQuantity());
                }
                return;
            }
        }
        toppings.add(topping);
    }

    public SandwichSize getSize() { return size; }
    public BreadType getBread() { return bread; }
    public boolean isToasted() { return toasted; }
    public List<Topping> getToppings() { return Collections.unmodifiableList(toppings); }

    public BigDecimal getPrice() {
        BigDecimal price = size.getBasePrice();
        for (Topping topping : toppings) {
            price = price.add(priceOf(topping));
        }
        return price;
    }

    /** Price of one topping on this sandwich: first serving plus any extra servings. */
    BigDecimal priceOf(Topping topping) {
        BigDecimal first;
        BigDecimal extra;
        switch (topping.getCategory()) {
            case MEAT -> {
                first = size.getMeatPrice();
                extra = size.getExtraMeatPrice();
            }
            case CHEESE -> {
                first = size.getCheesePrice();
                extra = size.getExtraCheesePrice();
            }
            default -> {
                return BigDecimal.ZERO;
            }
        }
        BigDecimal extraServings = BigDecimal.valueOf(topping.getQuantity() - 1L);
        return first.add(extra.multiply(extraServings));
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(size).append(" ").append(bread).append(" sandwich")
          .append(toasted ? " (toasted)" : "").append(" - ").append(Money.format(getPrice())).append("\n");
        for (Topping topping : toppings) {
            sb.append("    - ").append(topping);
            if (topping.isPremium()) {
                sb.append(" (+").append(Money.format(priceOf(topping))).append(")");
            }
            sb.append("\n");
        }
        return sb.toString().stripTrailing();
    }
}
