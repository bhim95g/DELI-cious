package com.pluralsight.controllers;

import com.pluralsight.dto.MenuResponse;
import com.pluralsight.services.OrderService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// http://localhost:8080/menu
@RestController
@RequestMapping("menu")
@CrossOrigin
public class MenuController {
    private final OrderService orderService;

    public MenuController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public MenuResponse getMenu() {
        return MenuResponse.from(orderService.getMenu());
    }
}
