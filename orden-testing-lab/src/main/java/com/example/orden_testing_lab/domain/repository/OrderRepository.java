package com.example.orden_testing_lab.domain.repository;

import com.example.orden_testing_lab.domain.model.Order;

public interface OrderRepository {

    Order save(Order order);
}
