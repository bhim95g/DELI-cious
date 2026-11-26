package com.pluralsight.dto;

import java.util.List;

/**
 * What the website sends to price or place an order.
 *
 * <pre>
 * {
 *   "customerName": "Bhim",
 *   "sandwiches": [{ "size": 8, "bread": "wheat", "toasted": true,
 *                    "toppings": [{ "name": "turkey", "quantity": 2 }, { "name": "lettuce" }] }],
 *   "drinks": [{ "size": "large", "flavor": "Coke" }],
 *   "chips":  [{ "flavor": "BBQ" }]
 * }
 * </pre>
 */
public record OrderRequest(String customerName,
                           List<SandwichRequest> sandwiches,
                           List<DrinkRequest> drinks,
                           List<ChipsRequest> chips) {

    /** Missing lists are treated as empty. */
    public OrderRequest {
        sandwiches = sandwiches == null ? List.of() : sandwiches;
        drinks = drinks == null ? List.of() : drinks;
        chips = chips == null ? List.of() : chips;
    }

    public record SandwichRequest(Integer size, String bread, boolean toasted, List<ToppingRequest> toppings) {
        public SandwichRequest {
            toppings = toppings == null ? List.of() : toppings;
        }
    }

    /** Quantity defaults to 1 when left out. */
    public record ToppingRequest(String name, Integer quantity) {
        public int quantityOrOne() {
            return quantity == null ? 1 : quantity;
        }
    }

    public record DrinkRequest(String size, String flavor) { }

    public record ChipsRequest(String flavor) { }
}
