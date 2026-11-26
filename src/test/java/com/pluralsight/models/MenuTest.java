package com.pluralsight.models;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuTest {

    private final Menu menu = Menu.standard();

    // Regression: the old receipt shows "meat" and "cheese" accepted as free premium toppings.
    @Test
    void unknownItemsAreRejected() {
        assertEquals(Optional.empty(), menu.categoryOf("meat"));
        assertThrows(IllegalArgumentException.class, () -> menu.topping("cheese"));
        assertThrows(IllegalArgumentException.class, () -> menu.topping("lettuce, tomato done"));
        assertThrows(IllegalArgumentException.class, () -> menu.bread("bagel"));
        assertThrows(IllegalArgumentException.class, () -> menu.drink("huge", "Coke"));
        assertThrows(IllegalArgumentException.class, () -> menu.drink("small", "Champagne"));
        assertThrows(IllegalArgumentException.class, () -> menu.chips("Truffle"));
    }

    @Test
    void lookupIgnoresCaseAndSpacing() {
        assertEquals(Optional.of(ToppingCategory.MEAT), menu.categoryOf("  Roast   Beef "));
        assertEquals("Iced Tea", menu.drink("MEDIUM", "iced tea").getFlavor());
        assertEquals("wheat", menu.bread("Wheat"));
        assertEquals("BBQ", menu.chips("bbq").getFlavor());
    }

    // Every premium topping on the menu must cost money at every size.
    @Test
    void everyPremiumToppingIsPricedAtEverySize() {
        for (ToppingCategory category : new ToppingCategory[]{ToppingCategory.MEAT, ToppingCategory.CHEESE}) {
            for (String name : menu.toppings(category)) {
                for (SandwichSize size : menu.getSizes()) {
                    Sandwich s = new Sandwich(size, "white", false);
                    Topping t = menu.topping(name);
                    assertTrue(s.priceOf(t).compareTo(BigDecimal.ZERO) > 0,
                            name + " is free on a " + size + " sandwich");
                }
            }
        }
    }

    @Test
    void toppingQuantityRules() {
        assertThrows(IllegalArgumentException.class, () -> menu.topping("ham", 0));
        assertThrows(IllegalArgumentException.class, () -> menu.topping("ham", Topping.MAX_SERVINGS + 1));
        assertThrows(IllegalArgumentException.class, () -> menu.topping("lettuce", 2));
    }

    // The point of step 2: prices are data. A menu with different prices charges those prices.
    @Test
    void pricesComeFromTheMenuData() {
        Menu custom = new Menu(
                List.of(new SandwichSize(6, new BigDecimal("9.00"), new BigDecimal("4.00"), new BigDecimal("2.00"),
                        new BigDecimal("1.00"), new BigDecimal("0.50"))),
                List.of("Sourdough"),
                Map.of("Wagyu", ToppingCategory.MEAT),
                List.of(new DrinkSize("Grande", new BigDecimal("4.25"))),
                List.of("Espresso Tonic"),
                Map.of("Truffle", new BigDecimal("3.75")));

        Sandwich s = new Sandwich(custom.size(6), custom.bread("sourdough"), true);
        s.addTopping(custom.topping("wagyu", 2));
        assertEquals(new BigDecimal("15.00"), s.getPrice()); // 9.00 + 4.00 + 2.00
        assertEquals(new BigDecimal("4.25"), custom.drink("grande", "espresso tonic").getPrice());
        assertEquals(new BigDecimal("3.75"), custom.chips("truffle").getPrice());
        assertThrows(IllegalArgumentException.class, () -> custom.size(8));
    }
}
