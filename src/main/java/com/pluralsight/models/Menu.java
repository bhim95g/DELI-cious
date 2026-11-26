package com.pluralsight.models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Everything that can be ordered, with prices.
 * The website loads this from the database; the console app uses {@link #standard()}.
 * Every item in an order is created through this class, so nothing off the menu can be ordered.
 */
public class Menu {

    private final List<SandwichSize> sizes;
    private final List<String> breads;
    private final Map<String, ToppingCategory> toppings;
    private final List<DrinkSize> drinkSizes;
    private final List<String> drinkFlavors;
    private final Map<String, BigDecimal> chips;

    public Menu(List<SandwichSize> sizes,
                List<String> breads,
                Map<String, ToppingCategory> toppings,
                List<DrinkSize> drinkSizes,
                List<String> drinkFlavors,
                Map<String, BigDecimal> chips) {
        this.sizes = List.copyOf(sizes);
        this.breads = breads.stream().map(Menu::normalize).toList();
        Map<String, ToppingCategory> t = new LinkedHashMap<>();
        toppings.forEach((name, category) -> t.put(normalize(name), category));
        this.toppings = Collections.unmodifiableMap(t);
        this.drinkSizes = List.copyOf(drinkSizes);
        this.drinkFlavors = List.copyOf(drinkFlavors);
        this.chips = Collections.unmodifiableMap(new LinkedHashMap<>(chips));
    }

    /** The standard DELI-cious menu. Matches the seed data in database/create_database.sql. */
    public static Menu standard() {
        Map<String, ToppingCategory> toppings = new LinkedHashMap<>();
        for (String t : List.of("lettuce", "tomato", "onion", "pickles", "peppers", "cucumber", "spinach")) {
            toppings.put(t, ToppingCategory.REGULAR);
        }
        for (String t : List.of("steak", "ham", "salami", "roast beef", "chicken", "bacon", "turkey")) {
            toppings.put(t, ToppingCategory.MEAT);
        }
        for (String t : List.of("american", "provolone", "cheddar", "swiss")) {
            toppings.put(t, ToppingCategory.CHEESE);
        }
        Map<String, BigDecimal> chips = new LinkedHashMap<>();
        for (String c : List.of("BBQ", "Sour Cream", "Jalapeño", "Regular", "Cheddar")) {
            chips.put(c, new BigDecimal("1.50"));
        }
        return new Menu(
                List.of(size(4, "5.50", "1.00", "0.50", "0.75", "0.30"),
                        size(8, "7.00", "2.00", "1.00", "1.50", "0.60"),
                        size(12, "8.50", "3.00", "1.50", "2.25", "0.90")),
                List.of("white", "wheat", "rye", "wrap"),
                toppings,
                List.of(new DrinkSize("small", new BigDecimal("2.00")),
                        new DrinkSize("medium", new BigDecimal("2.50")),
                        new DrinkSize("large", new BigDecimal("3.00"))),
                List.of("Coke", "Sprite", "Water", "Lemonade", "Iced Tea"),
                chips);
    }

    private static SandwichSize size(int inches, String base, String meat, String extraMeat,
                                     String cheese, String extraCheese) {
        return new SandwichSize(inches, new BigDecimal(base), new BigDecimal(meat), new BigDecimal(extraMeat),
                new BigDecimal(cheese), new BigDecimal(extraCheese));
    }

    // ---------- what's on the menu ----------

    public List<SandwichSize> getSizes() { return sizes; }
    public List<String> getBreads() { return breads; }
    public List<DrinkSize> getDrinkSizes() { return drinkSizes; }
    public List<String> getDrinkFlavors() { return drinkFlavors; }
    public List<String> getChipFlavors() { return new ArrayList<>(chips.keySet()); }
    public Map<String, BigDecimal> getChips() { return chips; }

    public List<String> toppings(ToppingCategory category) {
        return toppings.entrySet().stream()
                .filter(e -> e.getValue() == category)
                .map(Map.Entry::getKey)
                .toList();
    }

    public Optional<ToppingCategory> categoryOf(String toppingName) {
        if (toppingName == null) return Optional.empty();
        return Optional.ofNullable(toppings.get(normalize(toppingName)));
    }

    // ---------- creating items (throws IllegalArgumentException for anything not on the menu) ----------

    public SandwichSize size(int inches) {
        return sizes.stream().filter(s -> s.inches() == inches).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Not a sandwich size: " + inches));
    }

    public String bread(String name) {
        return match(breads, name)
                .orElseThrow(() -> new IllegalArgumentException("Not on the menu: " + name + " bread"));
    }

    public Topping topping(String name, int quantity) {
        ToppingCategory category = categoryOf(name)
                .orElseThrow(() -> new IllegalArgumentException("Not on the menu: " + name));
        return new Topping(name, category, quantity);
    }

    public Topping topping(String name) {
        return topping(name, 1);
    }

    public Drink drink(String sizeName, String flavor) {
        DrinkSize size = drinkSizes.stream()
                .filter(d -> sizeName != null && d.name().equals(normalize(sizeName)))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Not a drink size: " + sizeName));
        String menuFlavor = match(drinkFlavors, flavor)
                .orElseThrow(() -> new IllegalArgumentException("Not on the menu: " + flavor));
        return new Drink(size, menuFlavor);
    }

    public Chips chips(String flavor) {
        String menuFlavor = match(getChipFlavors(), flavor)
                .orElseThrow(() -> new IllegalArgumentException("Not on the menu: " + flavor + " chips"));
        return new Chips(menuFlavor, chips.get(menuFlavor));
    }

    // ---------- text helpers ----------

    /** Finds the menu spelling of an item, ignoring case and extra spaces. */
    public static Optional<String> match(List<String> options, String input) {
        if (input == null) return Optional.empty();
        String wanted = normalize(input);
        return options.stream().filter(o -> normalize(o).equals(wanted)).findFirst();
    }

    public static String normalize(String s) {
        return s.trim().replaceAll("\\s+", " ").toLowerCase();
    }
}
