package com.pluralsight;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderTest {

    @Test
    void drinkPricesBySize() {
        assertEquals(new BigDecimal("2.00"), new Drink(DrinkSize.SMALL, "Coke").getPrice());
        assertEquals(new BigDecimal("2.50"), new Drink(DrinkSize.MEDIUM, "Sprite").getPrice());
        assertEquals(new BigDecimal("3.00"), new Drink(DrinkSize.LARGE, "Water").getPrice());
    }

    // Regression: an unknown drink used to be added for $0.00.
    @Test
    void unknownDrinkOrChipsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Drink(DrinkSize.SMALL, "Champagne"));
        assertThrows(IllegalArgumentException.class, () -> new Chips("Truffle"));
        assertThrows(NullPointerException.class, () -> new Drink(null, "Coke"));
    }

    @Test
    void emptyOrder() {
        Order order = new Order();
        assertTrue(order.isEmpty());
        assertEquals(BigDecimal.ZERO, order.getTotal());
    }

    @Test
    void totalAddsEverything() {
        Order order = new Order();
        Sandwich s = new Sandwich(SandwichSize.EIGHT, BreadType.WHEAT, true);
        s.addTopping(new Topping("turkey"));
        order.addSandwich(s);                                   // 9.00
        order.addDrink(new Drink(DrinkSize.MEDIUM, "Lemonade")); // 2.50
        order.addChips(new Chips("bbq"));                        // 1.50
        assertFalse(order.isEmpty());
        assertEquals(3, order.itemCount());
        assertEquals(new BigDecimal("13.00"), order.getTotal());
    }

    // With doubles, adding 0.30 many times drifts (e.g. 2.9999999999999996). BigDecimal stays exact.
    @Test
    void totalsHaveNoRoundingDrift() {
        Order order = new Order();
        for (int i = 0; i < 10; i++) {
            Sandwich s = new Sandwich(SandwichSize.FOUR, BreadType.WHITE, false);
            s.addTopping(new Topping("swiss", 2)); // 5.50 + 0.75 + 0.30 = 6.55
            order.addSandwich(s);
        }
        assertEquals(new BigDecimal("65.50"), order.getTotal());
    }
}
