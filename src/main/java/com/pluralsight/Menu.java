package com.pluralsight;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The single source of truth for what can be ordered.
 * Every user choice is checked against this menu, so unknown items can't slip through for free.
 */
public final class Menu {
    private Menu() { }

    private static final Map<String, ToppingCategory> TOPPINGS = new LinkedHashMap<>();

    static {
        for (String t : List.of("lettuce", "tomato", "onion", "pickles", "peppers", "cucumber", "spinach")) {
            TOPPINGS.put(t, ToppingCategory.REGULAR);
        }
        for (String t : List.of("steak", "ham", "salami", "roast beef", "chicken", "bacon", "turkey")) {
            TOPPINGS.put(t, ToppingCategory.MEAT);
        }
        for (String t : List.of("american", "provolone", "cheddar", "swiss")) {
            TOPPINGS.put(t, ToppingCategory.CHEESE);
        }
    }

    private static final List<String> DRINK_FLAVORS = List.of("Coke", "Sprite", "Water", "Lemonade", "Iced Tea");
    private static final List<String> CHIP_FLAVORS = List.of("BBQ", "Sour Cream", "Jalapeño", "Regular", "Cheddar");

    public static List<String> toppings(ToppingCategory category) {
        return TOPPINGS.entrySet().stream()
                .filter(e -> e.getValue() == category)
                .map(Map.Entry::getKey)
                .toList();
    }

    /** Returns the category of a topping, or empty if it isn't on the menu. */
    public static Optional<ToppingCategory> categoryOf(String toppingName) {
        if (toppingName == null) return Optional.empty();
        return Optional.ofNullable(TOPPINGS.get(normalize(toppingName)));
    }

    public static List<String> drinkFlavors() { return DRINK_FLAVORS; }

    public static List<String> chipFlavors() { return CHIP_FLAVORS; }

    /** Finds the menu spelling of a flavor, ignoring case and extra spaces. */
    public static Optional<String> match(List<String> options, String input) {
        if (input == null) return Optional.empty();
        String wanted = normalize(input);
        return options.stream().filter(o -> normalize(o).equals(wanted)).findFirst();
    }

    static String normalize(String s) {
        return s.trim().replaceAll("\\s+", " ").toLowerCase();
    }
}
