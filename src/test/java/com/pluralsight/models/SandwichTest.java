package com.pluralsight.models;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SandwichTest {

    private final Menu menu = Menu.standard();

    private static BigDecimal money(String amount) {
        return new BigDecimal(amount);
    }

    private Sandwich sandwich(int inches) {
        return new Sandwich(menu.size(inches), menu.bread("white"), false);
    }

    @Test
    void plainSandwichCostsBasePriceForEachSize() {
        assertEquals(money("5.50"), sandwich(4).getPrice());
        assertEquals(money("7.00"), sandwich(8).getPrice());
        assertEquals(money("8.50"), sandwich(12).getPrice());
    }

    @Test
    void regularToppingsAreFree() {
        Sandwich s = sandwich(8);
        s.addTopping(menu.topping("lettuce"));
        s.addTopping(menu.topping("tomato"));
        assertEquals(money("7.00"), s.getPrice());
    }

    @Test
    void meatPriceDependsOnSize() {
        for (SandwichSize size : menu.getSizes()) {
            Sandwich s = new Sandwich(size, "white", false);
            s.addTopping(menu.topping("ham"));
            assertEquals(size.basePrice().add(size.meatPrice()), s.getPrice());
        }
    }

    // Regression: the old app always saved 1 serving, so extra meat was never charged.
    @Test
    void extraMeatServingsAreCharged() {
        Sandwich s = sandwich(8);
        s.addTopping(menu.topping("bacon", 3));
        // 7.00 base + 2.00 first serving + 2 x 1.00 extra
        assertEquals(money("11.00"), s.getPrice());
    }

    @Test
    void extraCheeseServingsAreCharged() {
        Sandwich s = sandwich(4);
        s.addTopping(menu.topping("swiss", 2));
        // 5.50 base + 0.75 + 0.30
        assertEquals(money("6.55"), s.getPrice());
    }

    // Regression: turkey was on the menu but missing from pricing, so it was free.
    @Test
    void turkeyIsChargedAsMeat() {
        Sandwich s = sandwich(12);
        s.addTopping(menu.topping("turkey"));
        assertEquals(money("11.50"), s.getPrice());
    }

    @Test
    void fullyLoadedFootlong() {
        Sandwich s = new Sandwich(menu.size(12), menu.bread("rye"), true);
        s.addTopping(menu.topping("bacon", 2));
        s.addTopping(menu.topping("swiss", 2));
        s.addTopping(menu.topping("onion"));
        // 8.50 + (3.00 + 1.50) + (2.25 + 0.90)
        assertEquals(money("16.15"), s.getPrice());
    }

    @Test
    void addingSameMeatTwiceMergesServings() {
        Sandwich s = sandwich(8);
        s.addTopping(menu.topping("ham", 1));
        s.addTopping(menu.topping("ham", 2));
        assertEquals(1, s.getToppings().size());
        assertEquals(3, s.getToppings().get(0).getQuantity());
        assertEquals(money("11.00"), s.getPrice());
    }

    @Test
    void mergingCannotGoOverMaxServings() {
        Sandwich s = sandwich(8);
        s.addTopping(menu.topping("ham", Topping.MAX_SERVINGS));
        assertThrows(IllegalArgumentException.class, () -> s.addTopping(menu.topping("ham", 1)));
    }

    @Test
    void addingSameRegularToppingTwiceIsIgnored() {
        Sandwich s = sandwich(8);
        s.addTopping(menu.topping("pickles"));
        s.addTopping(menu.topping("Pickles"));
        assertEquals(1, s.getToppings().size());
    }

    @Test
    void sizeAndBreadAreRequired() {
        assertThrows(NullPointerException.class, () -> new Sandwich(null, "white", false));
        assertThrows(NullPointerException.class, () -> new Sandwich(menu.size(4), null, false));
    }

    // Regression: a 6" sandwich used to be accepted and cost $0.00.
    @Test
    void unsupportedSizeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> menu.size(6));
        assertEquals(8, menu.size(8).inches());
    }
}
