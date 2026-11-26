package com.pluralsight;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SandwichTest {

    private static BigDecimal money(String amount) {
        return new BigDecimal(amount);
    }

    @Test
    void plainSandwichCostsBasePriceForEachSize() {
        assertEquals(money("5.50"), new Sandwich(SandwichSize.FOUR, BreadType.WHITE, false).getPrice());
        assertEquals(money("7.00"), new Sandwich(SandwichSize.EIGHT, BreadType.WHEAT, false).getPrice());
        assertEquals(money("8.50"), new Sandwich(SandwichSize.TWELVE, BreadType.RYE, true).getPrice());
    }

    @Test
    void regularToppingsAreFree() {
        Sandwich s = new Sandwich(SandwichSize.EIGHT, BreadType.WHEAT, true);
        s.addTopping(new Topping("lettuce"));
        s.addTopping(new Topping("tomato"));
        assertEquals(money("7.00"), s.getPrice());
    }

    @Test
    void meatPriceDependsOnSize() {
        for (SandwichSize size : SandwichSize.values()) {
            Sandwich s = new Sandwich(size, BreadType.WHITE, false);
            s.addTopping(new Topping("ham"));
            assertEquals(size.getBasePrice().add(size.getMeatPrice()), s.getPrice());
        }
    }

    // Regression: the old app always saved 1 serving, so extra meat was never charged.
    @Test
    void extraMeatServingsAreCharged() {
        Sandwich s = new Sandwich(SandwichSize.EIGHT, BreadType.WHITE, false);
        s.addTopping(new Topping("bacon", 3));
        // 7.00 base + 2.00 first serving + 2 x 1.00 extra
        assertEquals(money("11.00"), s.getPrice());
    }

    @Test
    void extraCheeseServingsAreCharged() {
        Sandwich s = new Sandwich(SandwichSize.FOUR, BreadType.WHITE, false);
        s.addTopping(new Topping("swiss", 2));
        // 5.50 base + 0.75 + 0.30
        assertEquals(money("6.55"), s.getPrice());
    }

    // Regression: turkey was on the menu but missing from pricing, so it was free.
    @Test
    void turkeyIsChargedAsMeat() {
        Sandwich s = new Sandwich(SandwichSize.TWELVE, BreadType.WRAP, false);
        s.addTopping(new Topping("turkey"));
        assertEquals(money("11.50"), s.getPrice());
    }

    @Test
    void fullyLoadedFootlong() {
        Sandwich s = new Sandwich(SandwichSize.TWELVE, BreadType.RYE, true);
        s.addTopping(new Topping("bacon", 2));
        s.addTopping(new Topping("swiss", 2));
        s.addTopping(new Topping("onion"));
        // 8.50 + (3.00 + 1.50) + (2.25 + 0.90)
        assertEquals(money("16.15"), s.getPrice());
    }

    @Test
    void addingSameMeatTwiceMergesServings() {
        Sandwich s = new Sandwich(SandwichSize.EIGHT, BreadType.WHITE, false);
        s.addTopping(new Topping("ham", 1));
        s.addTopping(new Topping("ham", 2));
        assertEquals(1, s.getToppings().size());
        assertEquals(3, s.getToppings().get(0).getQuantity());
        assertEquals(money("11.00"), s.getPrice());
    }

    @Test
    void addingSameRegularToppingTwiceIsIgnored() {
        Sandwich s = new Sandwich(SandwichSize.EIGHT, BreadType.WHITE, false);
        s.addTopping(new Topping("pickles"));
        s.addTopping(new Topping("Pickles"));
        assertEquals(1, s.getToppings().size());
    }

    @Test
    void sizeAndBreadAreRequired() {
        assertThrows(NullPointerException.class, () -> new Sandwich(null, BreadType.WHITE, false));
        assertThrows(NullPointerException.class, () -> new Sandwich(SandwichSize.FOUR, null, false));
    }

    // Regression: a 6" sandwich used to be accepted and cost $0.00.
    @Test
    void unsupportedSizeDoesNotExist() {
        assertEquals(java.util.Optional.empty(), SandwichSize.fromInches(6));
        assertEquals(java.util.Optional.of(SandwichSize.EIGHT), SandwichSize.fromInches(8));
    }
}
