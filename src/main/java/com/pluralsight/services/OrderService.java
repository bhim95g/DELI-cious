package com.pluralsight.services;

import com.pluralsight.data.MenuDao;
import com.pluralsight.data.OrderDao;
import com.pluralsight.dto.OrderRequest;
import com.pluralsight.dto.OrderRequest.ChipsRequest;
import com.pluralsight.dto.OrderRequest.DrinkRequest;
import com.pluralsight.dto.OrderRequest.SandwichRequest;
import com.pluralsight.dto.OrderRequest.ToppingRequest;
import com.pluralsight.dto.OrderResponse;
import com.pluralsight.models.Menu;
import com.pluralsight.models.Order;
import com.pluralsight.models.Sandwich;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Turns what the customer asked for into a priced order.
 * Prices always come from the menu in the database, never from the request,
 * so nobody can send their own prices.
 */
@Service
public class OrderService {
    public static final int MAX_ITEMS_PER_ORDER = 50;
    public static final int MAX_NAME_LENGTH = 100;

    private final MenuDao menuDao;
    private final OrderDao orderDao;

    public OrderService(MenuDao menuDao, OrderDao orderDao) {
        this.menuDao = menuDao;
        this.orderDao = orderDao;
    }

    public Menu getMenu() {
        return menuDao.getMenu();
    }

    /** Prices an order without saving it, so the website can show a live total. */
    public OrderResponse quote(OrderRequest request) {
        Order order = buildOrder(request, menuDao.getMenu());
        return OrderResponse.from(null, null, null, order);
    }

    public OrderResponse place(OrderRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Order details are required");
        }
        String name = request.customerName() == null ? "" : request.customerName().trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Customer name is required");
        }
        if (name.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Customer name is too long");
        }
        Order order = buildOrder(request, menuDao.getMenu());
        if (order.isEmpty()) {
            throw new IllegalArgumentException("Order is empty");
        }
        int id = orderDao.create(order, name);
        return orderDao.getById(id)
                .orElseThrow(() -> new IllegalStateException("Order " + id + " was saved but could not be read back"));
    }

    public Optional<OrderResponse> findOrder(int id) {
        return orderDao.getById(id);
    }

    public List<OrderResponse> recentOrders(int limit) {
        return orderDao.getRecent(Math.max(1, Math.min(limit, 100)));
    }

    /** Builds an order from a request. Anything not on the menu throws IllegalArgumentException. */
    static Order buildOrder(OrderRequest request, Menu menu) {
        if (request == null) {
            throw new IllegalArgumentException("Order details are required");
        }
        int items = request.sandwiches().size() + request.drinks().size() + request.chips().size();
        if (items > MAX_ITEMS_PER_ORDER) {
            throw new IllegalArgumentException("At most " + MAX_ITEMS_PER_ORDER + " items per order");
        }

        Order order = new Order();
        for (SandwichRequest s : request.sandwiches()) {
            if (s == null || s.size() == null) {
                throw new IllegalArgumentException("Each sandwich needs a size");
            }
            Sandwich sandwich = new Sandwich(menu.size(s.size()), menu.bread(s.bread()), s.toasted());
            for (ToppingRequest t : s.toppings()) {
                if (t == null) continue;
                sandwich.addTopping(menu.topping(t.name(), t.quantityOrOne()));
            }
            order.addSandwich(sandwich);
        }
        for (DrinkRequest d : request.drinks()) {
            if (d == null) continue;
            order.addDrink(menu.drink(d.size(), d.flavor()));
        }
        for (ChipsRequest c : request.chips()) {
            if (c == null) continue;
            order.addChips(menu.chips(c.flavor()));
        }
        return order;
    }
}
