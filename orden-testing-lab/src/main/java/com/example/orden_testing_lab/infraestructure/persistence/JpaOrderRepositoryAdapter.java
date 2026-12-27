package com.example.orden_testing_lab.infraestructure.persistence;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.example.orden_testing_lab.domain.model.Order;
import com.example.orden_testing_lab.domain.repository.OrderRepository;

@Repository
public class JpaOrderRepositoryAdapter implements OrderRepository {

    private final SpringDataOrderRepository springDataOrderRepository;

    public JpaOrderRepositoryAdapter(SpringDataOrderRepository springDataOrderRepository) {
        this.springDataOrderRepository = springDataOrderRepository;
    }

    @Override
    public Order save(Order order) {
        OrderEntity entity = OrderMapper.toEntity(order);
        OrderEntity savedEntity = springDataOrderRepository.save(entity);
        return OrderMapper.toDomain(savedEntity);
    }

    @Override
    public void deleteAll() {
        springDataOrderRepository.deleteAll();
    }

    @Override
    public List<Order> findAll() {
        return springDataOrderRepository.findAll().stream().map(OrderMapper::toDomain).toList();
    }

}
