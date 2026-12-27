package com.example.orden_testing_lab.domain.repository;

import java.util.List;

import com.example.orden_testing_lab.domain.model.Order;

public interface OrderRepository {

    Order save(Order order);

    void deleteAll();

    List<Order> findAll();
}
