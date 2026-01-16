package com.example.oms.controller;

import com.example.oms.entity.Order;
import com.example.oms.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Order Management", description = "REST APIs for Orders")
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/{id}")
    @Operation(summary = "Get order details")
    public Order getOrder(@PathVariable Long id) {
        return orderService.getOrderById(id);
    }

    @GetMapping("/high-value")
    @Operation(summary = "Get high value orders")
    public List<Order> getHighValueOrders(@RequestParam BigDecimal minAmount) {
        return orderService.getHighValueOrders(minAmount);
    }
}
