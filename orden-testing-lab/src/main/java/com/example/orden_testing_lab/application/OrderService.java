package com.example.orden_testing_lab.application;

import org.springframework.stereotype.Service;

import com.example.orden_testing_lab.domain.model.Order;
import com.example.orden_testing_lab.domain.repository.OrderRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Order create(CreateOrderCommand command) {
        Order order = new Order(command.quantity());
        return orderRepository.save(order);
    }
}
