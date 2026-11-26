# DELI-cious

A sandwich shop ordering app. Customers build custom sandwiches (size, bread, toasting, meats, cheeses and toppings), add drinks and chips, check out, and get a saved receipt.

This is currently a Java console app. The pricing and ordering logic is written to be reused as the backend of the upcoming DELI-cious website.

## Run it

Requires Java 17+ and Maven.

```bash
mvn package
java -jar target/DELI-cious-1.1-SNAPSHOT.jar
```

Receipts are saved to a `receipts/` folder in the directory you run from.

## Run the tests

```bash
mvn test
```

## Menu and pricing

| | 4" | 8" | 12" |
|---|---|---|---|
| Sandwich base | $5.50 | $7.00 | $8.50 |
| Meat (first serving) | $1.00 | $2.00 | $3.00 |
| Each extra meat serving | $0.50 | $1.00 | $1.50 |
| Cheese (first serving) | $0.75 | $1.50 | $2.25 |
| Each extra cheese serving | $0.30 | $0.60 | $0.90 |

- **Breads:** white, wheat, rye, wrap
- **Meats:** steak, ham, salami, roast beef, chicken, bacon, turkey
- **Cheeses:** american, provolone, cheddar, swiss
- **Regular toppings (free):** lettuce, tomato, onion, pickles, peppers, cucumber, spinach
- **Drinks:** small $2.00, medium $2.50, large $3.00 (Coke, Sprite, Water, Lemonade, Iced Tea)
- **Chips:** $1.50 (BBQ, Sour Cream, Jalapeño, Regular, Cheddar)

All prices live in `SandwichSize`, `DrinkSize` and `Chips`. All menu items live in `Menu`.

## Project structure

| Class | Purpose |
|---|---|
| `App` | Console menus and input handling |
| `Menu` | Everything that can be ordered |
| `Sandwich`, `Topping` | Sandwich building and pricing |
| `Drink`, `Chips` | Sides |
| `Order` | Items in an order and the total |
| `Receipt` | Formats and saves receipts |
| `SandwichSize`, `BreadType`, `DrinkSize`, `ToppingCategory` | Fixed choices and their prices |
| `Money` | Price formatting |
