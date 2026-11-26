package com.pluralsight.data;

import com.pluralsight.dto.OrderResponse;
import com.pluralsight.models.Order;

import java.util.List;
import java.util.Optional;

public interface OrderDao {
    /** Saves the order with the prices charged and returns the new order id. */
    int create(Order order, String customerName);

    Optional<OrderResponse> getById(int orderId);

    /** Newest orders first. */
    List<OrderResponse> getRecent(int limit);
}
