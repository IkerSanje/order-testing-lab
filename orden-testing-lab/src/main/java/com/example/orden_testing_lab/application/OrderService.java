package com.example.orden_testing_lab.application;

import org.springframework.stereotype.Service;

import com.example.orden_testing_lab.domain.Provider.StockProvider;
import com.example.orden_testing_lab.domain.model.Order;
import com.example.orden_testing_lab.domain.repository.OrderRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final StockProvider stockProvider;

    public OrderService(OrderRepository orderRepository, StockProvider stockProvider) {
        this.orderRepository = orderRepository;
        this.stockProvider = stockProvider;
    }

    public Order create(CreateOrderCommand command) {
        Order order = new Order(command.quantity());
        if (!stockProvider.hasStock(order.getQuantity())) {
            throw new IllegalArgumentException("Not enough stock");
        }
        return orderRepository.save(order);
    }
}
