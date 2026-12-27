package com.example.orden_testing_lab.infraestructure.persistence;

import com.example.orden_testing_lab.domain.model.Order;

public final class OrderMapper {

    private OrderMapper() {
    }

    public static OrderEntity toEntity(Order order) {
        OrderEntity entity = new OrderEntity(order.getQuantity());
        entity.setId(order.getId());
        return entity;
    }

    public static Order toDomain(OrderEntity entity) {
        return new Order(entity.getId(), entity.getQuantity());
    }
}
