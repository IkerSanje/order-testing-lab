package com.example.orden_testing_lab.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class OrderTest {

    @Test
    public void orderQuantityIsValid() {
        Order order = new Order(1L);
        assertEquals(1L, order.getQuantity());
    }

    @Test
    public void orderQuantityMustNotEqualZero() {
        assertThrows(IllegalArgumentException.class, () -> new Order(0L));
    }

    @Test
    public void orderQuantityMustNotBeNegative(){
        assertThrows(IllegalArgumentException.class, () -> new Order(-1L));
    }

    @Test
    public void orderQuantityMustNotBeNull() {
        assertThrows(IllegalArgumentException.class, () -> new Order(null));
    }

}
