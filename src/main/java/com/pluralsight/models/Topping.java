package com.pluralsight.models;

import java.util.Objects;

/** A topping on a sandwich. Create toppings through {@link Menu#topping} so only menu items are allowed. */
public class Topping {
    public static final int MAX_SERVINGS = 10;

    private final String name;
    private final ToppingCategory category;
    private int quantity;

    public Topping(String name, ToppingCategory category, int quantity) {
        this.name = Menu.normalize(Objects.requireNonNull(name, "name"));
        this.category = Objects.requireNonNull(category, "category");
        checkQuantity(category, quantity);
        this.quantity = quantity;
    }

    private static void checkQuantity(ToppingCategory category, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        if (quantity > MAX_SERVINGS) {
            throw new IllegalArgumentException("At most " + MAX_SERVINGS + " servings of a topping");
        }
        if (category == ToppingCategory.REGULAR && quantity != 1) {
            throw new IllegalArgumentException("Regular toppings come in one serving");
        }
    }

    public String getName() { return name; }
    public ToppingCategory getCategory() { return category; }
    public boolean isPremium() { return category.isPremium(); }
    public int getQuantity() { return quantity; }

    void addServings(int extra) {
        checkQuantity(category, quantity + extra);
        quantity += extra;
    }

    @Override
    public String toString() {
        return name + (quantity > 1 ? " x" + quantity : "");
    }
}
