package com.example.orden_testing_lab.infraestructure.rest;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.orden_testing_lab.application.OrderService;
import com.example.orden_testing_lab.domain.model.Order;
import com.example.orden_testing_lab.infraestructure.rest.dto.CreateOrderRequest;

@RestController
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/orders")
    public ResponseEntity<?> createOrder(@RequestBody CreateOrderRequest payload) {
        try {
            Order createdOrder = orderService.create(payload.toDomain(payload.quantity()));
            return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", "Quantity must be positive"));
        }
    }

}
