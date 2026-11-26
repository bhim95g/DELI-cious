package com.pluralsight.models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Order {
    private final List<Sandwich> sandwiches = new ArrayList<>();
    private final List<Drink> drinks = new ArrayList<>();
    private final List<Chips> chips = new ArrayList<>();

    public void addSandwich(Sandwich sandwich) { sandwiches.add(sandwich); }
    public void addDrink(Drink drink) { drinks.add(drink); }
    public void addChips(Chips chip) { chips.add(chip); }

    public List<Sandwich> getSandwiches() { return Collections.unmodifiableList(sandwiches); }
    public List<Drink> getDrinks() { return Collections.unmodifiableList(drinks); }
    public List<Chips> getChips() { return Collections.unmodifiableList(chips); }

    public boolean isEmpty() {
        return sandwiches.isEmpty() && drinks.isEmpty() && chips.isEmpty();
    }

    public int itemCount() {
        return sandwiches.size() + drinks.size() + chips.size();
    }

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (Sandwich s : sandwiches) total = total.add(s.getPrice());
        for (Drink d : drinks) total = total.add(d.getPrice());
        for (Chips c : chips) total = total.add(c.getPrice());
        return total;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("----- Order Summary -----\n");
        if (isEmpty()) sb.append("(no items yet)\n");
        for (Sandwich s : sandwiches) sb.append(s).append("\n");
        for (Drink d : drinks) sb.append(d).append("\n");
        for (Chips c : chips) sb.append(c).append("\n");
        sb.append("-------------------------\n");
        sb.append("Total: ").append(Money.format(getTotal())).append("\n");
        return sb.toString();
    }
}
