package com.pluralsight.dto;

import com.pluralsight.models.Chips;
import com.pluralsight.models.Drink;
import com.pluralsight.models.Order;
import com.pluralsight.models.Sandwich;
import com.pluralsight.models.Topping;
import com.pluralsight.models.ToppingCategory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * A priced order, sent back to the website.
 * For a quote, id and createdAt are null. For a saved order, prices are what the customer was charged.
 */
public record OrderResponse(Integer id,
                            String customerName,
                            LocalDateTime createdAt,
                            List<SandwichLine> sandwiches,
                            List<DrinkLine> drinks,
                            List<ChipsLine> chips,
                            BigDecimal total) {

    public record SandwichLine(int size, String bread, boolean toasted, List<ToppingLine> toppings, BigDecimal price) { }

    public record ToppingLine(String name, ToppingCategory category, int quantity, BigDecimal price) { }

    public record DrinkLine(String size, String flavor, BigDecimal price) { }

    public record ChipsLine(String flavor, BigDecimal price) { }

    public static OrderResponse from(Integer id, String customerName, LocalDateTime createdAt, Order order) {
        List<SandwichLine> sandwiches = order.getSandwiches().stream().map(OrderResponse::line).toList();
        List<DrinkLine> drinks = order.getDrinks().stream().map(OrderResponse::line).toList();
        List<ChipsLine> chips = order.getChips().stream().map(OrderResponse::line).toList();
        return new OrderResponse(id, customerName, createdAt, sandwiches, drinks, chips, order.getTotal());
    }

    private static SandwichLine line(Sandwich s) {
        List<ToppingLine> toppings = s.getToppings().stream()
                .map(t -> line(s, t))
                .toList();
        return new SandwichLine(s.getSize().inches(), s.getBread(), s.isToasted(), toppings, s.getPrice());
    }

    private static ToppingLine line(Sandwich s, Topping t) {
        return new ToppingLine(t.getName(), t.getCategory(), t.getQuantity(), s.priceOf(t));
    }

    private static DrinkLine line(Drink d) {
        return new DrinkLine(d.getSize().name(), d.getFlavor(), d.getPrice());
    }

    private static ChipsLine line(Chips c) {
        return new ChipsLine(c.getFlavor(), c.getPrice());
    }
}
