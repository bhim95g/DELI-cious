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
import com.pluralsight.models.ToppingCategory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests the ordering rules without a database, using in-memory stand-ins for the DAOs. */
class OrderServiceTest {

    /** Keeps saved orders in a list instead of MySQL. */
    private static class InMemoryOrderDao implements OrderDao {
        final List<OrderResponse> saved = new ArrayList<>();

        @Override
        public int create(Order order, String customerName) {
            int id = saved.size() + 1;
            saved.add(OrderResponse.from(id, customerName, LocalDateTime.now(), order));
            return id;
        }

        @Override
        public Optional<OrderResponse> getById(int orderId) {
            return saved.stream().filter(o -> o.id() == orderId).findFirst();
        }

        @Override
        public List<OrderResponse> getRecent(int limit) {
            List<OrderResponse> newest = new ArrayList<>(saved);
            Collections.reverse(newest);
            return newest.subList(0, Math.min(limit, newest.size()));
        }
    }

    private final MenuDao menuDao = Menu::standard;
    private final InMemoryOrderDao orderDao = new InMemoryOrderDao();
    private final OrderService service = new OrderService(menuDao, orderDao);

    private static OrderRequest sampleRequest(String name) {
        return new OrderRequest(name,
                List.of(new SandwichRequest(8, "wheat", true, List.of(
                        new ToppingRequest("turkey", 2),
                        new ToppingRequest("swiss", null),
                        new ToppingRequest("lettuce", null)))),
                List.of(new DrinkRequest("large", "Coke")),
                List.of(new ChipsRequest("BBQ")));
    }

    @Test
    void quotePricesTheOrderWithoutSaving() {
        OrderResponse quote = service.quote(sampleRequest(null));
        // 7.00 + turkey (2.00 + 1.00) + swiss 1.50 = 11.50; + 3.00 drink + 1.50 chips
        assertEquals(new BigDecimal("16.00"), quote.total());
        assertEquals(new BigDecimal("11.50"), quote.sandwiches().get(0).price());
        assertEquals(new BigDecimal("3.00"), quote.sandwiches().get(0).toppings().get(0).price());
        assertEquals(ToppingCategory.MEAT, quote.sandwiches().get(0).toppings().get(0).category());
        assertNull(quote.id());
        assertTrue(orderDao.saved.isEmpty());
    }

    @Test
    void placeSavesAndReturnsTheOrder() {
        OrderResponse placed = service.place(sampleRequest("  Bhim  "));
        assertEquals(1, placed.id());
        assertEquals("Bhim", placed.customerName());
        assertEquals(new BigDecimal("16.00"), placed.total());
        assertEquals(1, orderDao.saved.size());
        assertEquals(Optional.of(placed), service.findOrder(1));
    }

    @Test
    void placeNeedsANameAndAtLeastOneItem() {
        assertThrows(IllegalArgumentException.class, () -> service.place(sampleRequest(null)));
        assertThrows(IllegalArgumentException.class, () -> service.place(sampleRequest("   ")));
        assertThrows(IllegalArgumentException.class, () -> service.place(sampleRequest("x".repeat(101))));
        assertThrows(IllegalArgumentException.class,
                () -> service.place(new OrderRequest("Bhim", null, null, null)));
        assertTrue(orderDao.saved.isEmpty());
    }

    @Test
    void offMenuItemsAreRejectedWithAClearMessage() {
        OrderRequest caviar = new OrderRequest("Bhim",
                List.of(new SandwichRequest(8, "wheat", false, List.of(new ToppingRequest("caviar", 1)))),
                null, null);
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> service.quote(caviar));
        assertEquals("Not on the menu: caviar", e.getMessage());

        OrderRequest noSize = new OrderRequest("Bhim",
                List.of(new SandwichRequest(null, "wheat", false, null)), null, null);
        assertThrows(IllegalArgumentException.class, () -> service.quote(noSize));

        OrderRequest badSize = new OrderRequest("Bhim",
                List.of(new SandwichRequest(6, "wheat", false, null)), null, null);
        assertThrows(IllegalArgumentException.class, () -> service.quote(badSize));
    }

    @Test
    void tooManyServingsOrItemsAreRejected() {
        OrderRequest piledHigh = new OrderRequest("Bhim",
                List.of(new SandwichRequest(8, "wheat", false, List.of(new ToppingRequest("ham", 11)))),
                null, null);
        assertThrows(IllegalArgumentException.class, () -> service.quote(piledHigh));

        List<ChipsRequest> lotsOfChips = new ArrayList<>();
        for (int i = 0; i <= OrderService.MAX_ITEMS_PER_ORDER; i++) lotsOfChips.add(new ChipsRequest("BBQ"));
        assertThrows(IllegalArgumentException.class,
                () -> service.quote(new OrderRequest("Bhim", null, null, lotsOfChips)));
    }

    @Test
    void recentOrdersAreNewestFirst() {
        service.place(sampleRequest("First"));
        service.place(sampleRequest("Second"));
        List<OrderResponse> recent = service.recentOrders(10);
        assertEquals("Second", recent.get(0).customerName());
        assertEquals("First", recent.get(1).customerName());
    }
}
