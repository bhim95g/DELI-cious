package com.pluralsight.dto;

import com.pluralsight.models.DrinkSize;
import com.pluralsight.models.Menu;
import com.pluralsight.models.SandwichSize;
import com.pluralsight.models.ToppingCategory;

import java.math.BigDecimal;
import java.util.List;

/** The full menu with prices, in the shape the website needs to draw the sandwich builder. */
public record MenuResponse(List<SandwichSize> sizes,
                           List<String> breads,
                           Toppings toppings,
                           List<DrinkSize> drinkSizes,
                           List<String> drinkFlavors,
                           List<ChipsItem> chips) {

    public record Toppings(List<String> regular, List<String> meats, List<String> cheeses) { }

    public record ChipsItem(String flavor, BigDecimal price) { }

    public static MenuResponse from(Menu menu) {
        return new MenuResponse(
                menu.getSizes(),
                menu.getBreads(),
                new Toppings(menu.toppings(ToppingCategory.REGULAR),
                        menu.toppings(ToppingCategory.MEAT),
                        menu.toppings(ToppingCategory.CHEESE)),
                menu.getDrinkSizes(),
                menu.getDrinkFlavors(),
                menu.getChips().entrySet().stream()
                        .map(e -> new ChipsItem(e.getKey(), e.getValue()))
                        .toList());
    }
}
