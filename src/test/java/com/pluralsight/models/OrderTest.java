package com.pluralsight.models;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrderTest {

    private final Menu menu = Menu.standard();

    @Test
    void drinkPricesBySize() {
        assertEquals(new BigDecimal("2.00"), menu.drink("small", "Coke").getPrice());
        assertEquals(new BigDecimal("2.50"), menu.drink("medium", "Sprite").getPrice());
        assertEquals(new BigDecimal("3.00"), menu.drink("large", "Water").getPrice());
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
        Sandwich s = new Sandwich(menu.size(8), menu.bread("wheat"), true);
        s.addTopping(menu.topping("turkey"));
        order.addSandwich(s);                             // 9.00
        order.addDrink(menu.drink("medium", "Lemonade")); // 2.50
        order.addChips(menu.chips("bbq"));                 // 1.50
        assertFalse(order.isEmpty());
        assertEquals(3, order.itemCount());
        assertEquals(new BigDecimal("13.00"), order.getTotal());
    }

    // With doubles, adding 0.30 many times drifts (e.g. 2.9999999999999996). BigDecimal stays exact.
    @Test
    void totalsHaveNoRoundingDrift() {
        Order order = new Order();
        for (int i = 0; i < 10; i++) {
            Sandwich s = new Sandwich(menu.size(4), "white", false);
            s.addTopping(menu.topping("swiss", 2)); // 5.50 + 0.75 + 0.30 = 6.55
            order.addSandwich(s);
        }
        assertEquals(new BigDecimal("65.50"), order.getTotal());
    }
}
