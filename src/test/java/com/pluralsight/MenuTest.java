package com.pluralsight;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MenuTest {

    // Regression: the old receipt shows "meat" and "cheese" accepted as free premium toppings.
    @Test
    void unknownToppingsAreRejected() {
        assertEquals(Optional.empty(), Menu.categoryOf("meat"));
        assertEquals(Optional.empty(), Menu.categoryOf("lettuce, tomato done"));
        assertThrows(IllegalArgumentException.class, () -> new Topping("cheese", 1));
    }

    @Test
    void lookupIgnoresCaseAndSpacing() {
        assertEquals(Optional.of(ToppingCategory.MEAT), Menu.categoryOf("  Roast   Beef "));
        assertEquals(Optional.of("Iced Tea"), Menu.match(Menu.drinkFlavors(), "iced tea"));
    }

    // Every premium topping on the menu must cost money at every size.
    @Test
    void everyPremiumToppingIsPricedAtEverySize() {
        for (ToppingCategory category : new ToppingCategory[]{ToppingCategory.MEAT, ToppingCategory.CHEESE}) {
            for (String name : Menu.toppings(category)) {
                for (SandwichSize size : SandwichSize.values()) {
                    Sandwich s = new Sandwich(size, BreadType.WHITE, false);
                    Topping t = new Topping(name);
                    assertTrue(s.priceOf(t).compareTo(BigDecimal.ZERO) > 0,
                            name + " is free on a " + size + " sandwich");
                }
            }
        }
    }

    @Test
    void toppingQuantityRules() {
        assertThrows(IllegalArgumentException.class, () -> new Topping("ham", 0));
        assertThrows(IllegalArgumentException.class, () -> new Topping("lettuce", 2));
    }
}
