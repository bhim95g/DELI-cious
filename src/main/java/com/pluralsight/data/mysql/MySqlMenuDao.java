package com.pluralsight.data.mysql;

import com.pluralsight.data.MenuDao;
import com.pluralsight.models.DrinkSize;
import com.pluralsight.models.Menu;
import com.pluralsight.models.SandwichSize;
import com.pluralsight.models.ToppingCategory;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class MySqlMenuDao extends MySqlDaoBase implements MenuDao {

    public MySqlMenuDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    public Menu getMenu() {
        try (Connection connection = getConnection()) {
            List<SandwichSize> sizes = new ArrayList<>();
            String sizeSql = """
                    SELECT inches, base_price, meat_price, extra_meat_price, cheese_price, extra_cheese_price
                    FROM sandwich_sizes
                    ORDER BY inches""";
            try (PreparedStatement statement = connection.prepareStatement(sizeSql);
                 ResultSet row = statement.executeQuery()) {
                while (row.next()) {
                    sizes.add(new SandwichSize(
                            row.getInt("inches"),
                            row.getBigDecimal("base_price"),
                            row.getBigDecimal("meat_price"),
                            row.getBigDecimal("extra_meat_price"),
                            row.getBigDecimal("cheese_price"),
                            row.getBigDecimal("extra_cheese_price")));
                }
            }

            List<String> breads = names(connection,
                    "SELECT name FROM breads WHERE active = TRUE ORDER BY bread_id");

            Map<String, ToppingCategory> toppings = new LinkedHashMap<>();
            String toppingSql = "SELECT name, category FROM toppings WHERE active = TRUE ORDER BY topping_id";
            try (PreparedStatement statement = connection.prepareStatement(toppingSql);
                 ResultSet row = statement.executeQuery()) {
                while (row.next()) {
                    toppings.put(row.getString("name"), ToppingCategory.valueOf(row.getString("category")));
                }
            }

            List<DrinkSize> drinkSizes = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT name, price FROM drink_sizes ORDER BY price");
                 ResultSet row = statement.executeQuery()) {
                while (row.next()) {
                    drinkSizes.add(new DrinkSize(row.getString("name"), row.getBigDecimal("price")));
                }
            }

            List<String> drinkFlavors = names(connection,
                    "SELECT name FROM drink_flavors WHERE active = TRUE ORDER BY drink_flavor_id");

            Map<String, BigDecimal> chips = new LinkedHashMap<>();
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT name, price FROM chip_flavors WHERE active = TRUE ORDER BY chip_flavor_id");
                 ResultSet row = statement.executeQuery()) {
                while (row.next()) {
                    chips.put(row.getString("name"), row.getBigDecimal("price"));
                }
            }

            return new Menu(sizes, breads, toppings, drinkSizes, drinkFlavors, chips);
        } catch (SQLException e) {
            throw new RuntimeException("Could not load the menu", e);
        }
    }

    private static List<String> names(Connection connection, String sql) throws SQLException {
        List<String> names = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet row = statement.executeQuery()) {
            while (row.next()) {
                names.add(row.getString("name"));
            }
        }
        return names;
    }
}
