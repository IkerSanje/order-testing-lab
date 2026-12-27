package com.example.orden_testing_lab.infraestructure.persistencen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import com.example.orden_testing_lab.domain.model.Order;
import com.example.orden_testing_lab.infraestructure.persistence.JpaOrderRepositoryAdapter;
import com.example.orden_testing_lab.infraestructure.persistence.OrderEntity;

import jakarta.persistence.EntityManager;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@Import(JpaOrderRepositoryAdapter.class)
public class JpaOrderRespositoryAdapterTest {

    @Autowired
    JpaOrderRepositoryAdapter jpaOrderRepositoryAdapter;

    @Autowired
    EntityManager entityManager;

    @ParameterizedTest
    @ValueSource(longs = { 1L, 5L, 100L })
    void saveNewOrder(Long quantity) {
        Order saved = jpaOrderRepositoryAdapter.save(new Order(quantity));

        entityManager.flush();
        entityManager.clear();

        assertEquals(saved.getId(), entityManager.find(OrderEntity.class, saved.getId()).getId());
        assertEquals(saved.getQuantity(), entityManager.find(OrderEntity.class, saved.getId()).getQuantity());
    }

    @ParameterizedTest
    @ValueSource(longs = { 1L, 5L, 100L })
    void ensureGeneratedIdIsNotNull(Long quantity) {
        Order saved = jpaOrderRepositoryAdapter.save(new Order(quantity));

        assertNotNull(saved.getId());
    }
}
