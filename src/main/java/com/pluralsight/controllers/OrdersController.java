package com.pluralsight.controllers;

import com.pluralsight.dto.OrderRequest;
import com.pluralsight.dto.OrderResponse;
import com.pluralsight.services.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// http://localhost:8080/orders
@RestController
@RequestMapping("orders")
@CrossOrigin
public class OrdersController {
    private final OrderService orderService;

    public OrdersController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** Prices an order without saving it (for the live total in the sandwich builder). */
    @PostMapping("quote")
    public OrderResponse quote(@RequestBody OrderRequest request) {
        return orderService.quote(request);
    }

    /** Places and saves an order. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse placeOrder(@RequestBody OrderRequest request) {
        return orderService.place(request);
    }

    @GetMapping("{id}")
    public OrderResponse getOrder(@PathVariable("id") int id) {
        return orderService.findOrder(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    /** Newest orders first. Will be limited to staff once accounts are added. */
    @GetMapping
    public List<OrderResponse> recentOrders(@RequestParam(name = "limit", defaultValue = "20") int limit) {
        return orderService.recentOrders(limit);
    }
}
