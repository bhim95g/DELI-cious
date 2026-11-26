package com.pluralsight;

/** A topping on a sandwich. Only toppings on the {@link Menu} can be created. */
public class Topping {
    private final String name;
    private final ToppingCategory category;
    private int quantity;

    public Topping(String name, int quantity) {
        this.category = Menu.categoryOf(name)
                .orElseThrow(() -> new IllegalArgumentException("Not on the menu: " + name));
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        if (category == ToppingCategory.REGULAR && quantity != 1) {
            throw new IllegalArgumentException("Regular toppings come in one serving");
        }
        this.name = Menu.normalize(name);
        this.quantity = quantity;
    }

    public Topping(String name) {
        this(name, 1);
    }

    public String getName() { return name; }
    public ToppingCategory getCategory() { return category; }
    public boolean isPremium() { return category.isPremium(); }
    public int getQuantity() { return quantity; }

    void addServings(int extra) {
        if (extra < 1) throw new IllegalArgumentException("Must add at least 1 serving");
        if (!isPremium()) throw new IllegalArgumentException("Regular toppings come in one serving");
        quantity += extra;
    }

    @Override
    public String toString() {
        return name + (quantity > 1 ? " x" + quantity : "");
    }
}
