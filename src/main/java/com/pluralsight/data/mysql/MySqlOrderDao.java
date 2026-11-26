package com.pluralsight.data.mysql;

import com.pluralsight.data.OrderDao;
import com.pluralsight.dto.OrderResponse;
import com.pluralsight.dto.OrderResponse.ChipsLine;
import com.pluralsight.dto.OrderResponse.DrinkLine;
import com.pluralsight.dto.OrderResponse.SandwichLine;
import com.pluralsight.dto.OrderResponse.ToppingLine;
import com.pluralsight.models.Chips;
import com.pluralsight.models.Drink;
import com.pluralsight.models.Order;
import com.pluralsight.models.Sandwich;
import com.pluralsight.models.Topping;
import com.pluralsight.models.ToppingCategory;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class MySqlOrderDao extends MySqlDaoBase implements OrderDao {

    public MySqlOrderDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public int create(Order order, String customerName) {
        try (Connection connection = getConnection()) {
            // All rows for one order are saved together, or none are.
            connection.setAutoCommit(false);
            try {
                int orderId = insert(connection,
                        "INSERT INTO orders (customer_name, total) VALUES (?, ?)",
                        customerName, order.getTotal());

                for (Sandwich sandwich : order.getSandwiches()) {
                    int sandwichId = insert(connection,
                            "INSERT INTO order_sandwiches (order_id, size_inches, bread, toasted, price) VALUES (?, ?, ?, ?, ?)",
                            orderId, sandwich.getSize().inches(), sandwich.getBread(), sandwich.isToasted(),
                            sandwich.getPrice());
                    for (Topping topping : sandwich.getToppings()) {
                        insert(connection,
                                "INSERT INTO order_sandwich_toppings (order_sandwich_id, topping, category, quantity, price) VALUES (?, ?, ?, ?, ?)",
                                sandwichId, topping.getName(), topping.getCategory().name(), topping.getQuantity(),
                                sandwich.priceOf(topping));
                    }
                }
                for (Drink drink : order.getDrinks()) {
                    insert(connection,
                            "INSERT INTO order_drinks (order_id, size, flavor, price) VALUES (?, ?, ?, ?)",
                            orderId, drink.getSize().name(), drink.getFlavor(), drink.getPrice());
                }
                for (Chips chips : order.getChips()) {
                    insert(connection,
                            "INSERT INTO order_chips (order_id, flavor, price) VALUES (?, ?, ?)",
                            orderId, chips.getFlavor(), chips.getPrice());
                }

                connection.commit();
                return orderId;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not save the order", e);
        }
    }

    @Override
    public Optional<OrderResponse> getById(int orderId) {
        try (Connection connection = getConnection()) {
            return load(connection, orderId);
        } catch (SQLException e) {
            throw new RuntimeException("Could not load order " + orderId, e);
        }
    }

    @Override
    public List<OrderResponse> getRecent(int limit) {
        try (Connection connection = getConnection()) {
            List<Integer> ids = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT order_id FROM orders ORDER BY created_at DESC, order_id DESC LIMIT ?")) {
                statement.setInt(1, limit);
                try (ResultSet row = statement.executeQuery()) {
                    while (row.next()) ids.add(row.getInt("order_id"));
                }
            }
            List<OrderResponse> orders = new ArrayList<>();
            for (int id : ids) {
                load(connection, id).ifPresent(orders::add);
            }
            return orders;
        } catch (SQLException e) {
            throw new RuntimeException("Could not load orders", e);
        }
    }

    // ---------- helpers ----------

    private Optional<OrderResponse> load(Connection connection, int orderId) throws SQLException {
        String customerName;
        LocalDateTime createdAt;
        BigDecimal total;
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT customer_name, created_at, total FROM orders WHERE order_id = ?")) {
            statement.setInt(1, orderId);
            try (ResultSet row = statement.executeQuery()) {
                if (!row.next()) return Optional.empty();
                customerName = row.getString("customer_name");
                createdAt = row.getTimestamp("created_at").toLocalDateTime();
                total = row.getBigDecimal("total");
            }
        }

        List<SandwichLine> sandwiches = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT order_sandwich_id, size_inches, bread, toasted, price FROM order_sandwiches "
                        + "WHERE order_id = ? ORDER BY order_sandwich_id")) {
            statement.setInt(1, orderId);
            try (ResultSet row = statement.executeQuery()) {
                while (row.next()) {
                    sandwiches.add(new SandwichLine(
                            row.getInt("size_inches"),
                            row.getString("bread"),
                            row.getBoolean("toasted"),
                            loadToppings(connection, row.getInt("order_sandwich_id")),
                            row.getBigDecimal("price")));
                }
            }
        }

        List<DrinkLine> drinks = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT size, flavor, price FROM order_drinks WHERE order_id = ? ORDER BY order_drink_id")) {
            statement.setInt(1, orderId);
            try (ResultSet row = statement.executeQuery()) {
                while (row.next()) {
                    drinks.add(new DrinkLine(row.getString("size"), row.getString("flavor"), row.getBigDecimal("price")));
                }
            }
        }

        List<ChipsLine> chips = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT flavor, price FROM order_chips WHERE order_id = ? ORDER BY order_chips_id")) {
            statement.setInt(1, orderId);
            try (ResultSet row = statement.executeQuery()) {
                while (row.next()) {
                    chips.add(new ChipsLine(row.getString("flavor"), row.getBigDecimal("price")));
                }
            }
        }

        return Optional.of(new OrderResponse(orderId, customerName, createdAt, sandwiches, drinks, chips, total));
    }

    private List<ToppingLine> loadToppings(Connection connection, int sandwichId) throws SQLException {
        List<ToppingLine> toppings = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT topping, category, quantity, price FROM order_sandwich_toppings "
                        + "WHERE order_sandwich_id = ? ORDER BY order_topping_id")) {
            statement.setInt(1, sandwichId);
            try (ResultSet row = statement.executeQuery()) {
                while (row.next()) {
                    toppings.add(new ToppingLine(
                            row.getString("topping"),
                            ToppingCategory.valueOf(row.getString("category")),
                            row.getInt("quantity"),
                            row.getBigDecimal("price")));
                }
            }
        }
        return toppings;
    }

    /** Runs an INSERT with the given values and returns the generated id. */
    private static int insert(Connection connection, String sql, Object... values) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < values.length; i++) {
                statement.setObject(i + 1, values[i]);
            }
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("No id was generated for: " + sql);
    }
}
