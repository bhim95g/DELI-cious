# DELI-cious

A sandwich shop ordering system. Customers build custom sandwiches (size, bread, toasting, meats, cheeses and toppings), add drinks and chips, and place orders.

It has two front ends that share the same pricing and ordering code:

- **Web API** (Spring Boot + MySQL): the backend for the upcoming DELI-cious website.
- **Console app**: the original text-menu version.

## Set up the database

1. Open MySQL Workbench and connect to your local MySQL server.
2. Open `database/create_database.sql` and run the whole file (⚡ button).

This creates the `delicious` database with the full menu. Running it again resets everything, including saved orders.

The app connects as `root` with password `yearup`. If your password is different, change `spring.datasource.password` in `src/main/resources/application.properties`, or set a `DB_PASSWORD` environment variable.

## Run the web API

Run `DeliciousApplication` from IntelliJ, or:

```bash
mvn spring-boot:run
```

The API starts at http://localhost:8080

## API

| Method | URL | What it does |
|---|---|---|
| GET | `/menu` | Full menu with prices |
| POST | `/orders/quote` | Prices an order without saving it (for live totals) |
| POST | `/orders` | Places and saves an order (returns `201 Created`) |
| GET | `/orders/{id}` | One saved order |
| GET | `/orders?limit=20` | Newest orders first |

Example order body for `POST /orders` (and `/orders/quote`, where `customerName` is optional):

```json
{
  "customerName": "Bhim",
  "sandwiches": [
    {
      "size": 8,
      "bread": "wheat",
      "toasted": true,
      "toppings": [
        { "name": "turkey", "quantity": 2 },
        { "name": "swiss" },
        { "name": "lettuce" }
      ]
    }
  ],
  "drinks": [ { "size": "large", "flavor": "Coke" } ],
  "chips": [ { "flavor": "BBQ" } ]
}
```

That order costs **$16.00**. Topping `quantity` defaults to 1. Anything not on the menu returns `400 Bad Request` with a message such as `{"error": "Not on the menu: caviar"}`.

Prices always come from the database, never from the request. Each saved order stores the prices that were charged, so changing the menu later doesn't change old orders.

## Run the console app

Run `com.pluralsight.console.App` from IntelliJ. It uses the standard menu built into the code and doesn't need the database. Receipts are saved to a `receipts/` folder.

## Run the tests

```bash
mvn test
```

The tests don't need MySQL.

## Changing the menu

Edit the menu tables in MySQL. For example:

```sql
UPDATE sandwich_sizes SET base_price = 7.50 WHERE inches = 8;          -- new price
INSERT INTO toppings (name, category) VALUES ('avocado', 'REGULAR');   -- new topping
UPDATE toppings SET active = FALSE WHERE name = 'salami';              -- hide an item
```

Restart isn't needed; the menu is read fresh for each request.

## Project structure

| Package | Purpose |
|---|---|
| `models` | Menu, sandwiches, toppings, drinks, chips, orders and all pricing |
| `services` | `OrderService`: turns a request into a priced order |
| `controllers` | REST endpoints |
| `data`, `data.mysql` | DAOs that read the menu and save orders in MySQL |
| `dto` | JSON request and response shapes |
| `console` | The console app and receipts |
