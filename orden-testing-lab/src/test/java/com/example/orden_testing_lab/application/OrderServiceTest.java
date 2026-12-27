package com.example.orden_testing_lab.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.orden_testing_lab.domain.Provider.StockProvider;
import com.example.orden_testing_lab.domain.model.Order;
import com.example.orden_testing_lab.domain.repository.OrderRepository;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    OrderRepository orderRepository;

    @Mock
    StockProvider stockProvider;

    @InjectMocks
    OrderService orderService;

    @ParameterizedTest
    @ValueSource(longs = { 1L, 5L, 100L })
    void createsOrderWithValidQuantity(long quantity) {

        CreateOrderCommand command = new CreateOrderCommand(quantity);

        when(stockProvider.hasStock(quantity)).thenReturn(true);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order result = orderService.create(command);

        assertEquals(quantity, result.getQuantity());
        verify(orderRepository).save(result);
    }

    @ParameterizedTest
    @ValueSource(longs = { 0L, -1L })
    void rejectOrdersWithInvalidQuantity(long quantity) {
        CreateOrderCommand command = new CreateOrderCommand(quantity);

        assertThrows(IllegalArgumentException.class, () -> orderService.create(command));

        verify(orderRepository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(longs = { 1L, 5L, 100L })
    void enoughStockToCreateOrder(Long quantity) {
        CreateOrderCommand command = new CreateOrderCommand(quantity);

        when(stockProvider.hasStock(command.quantity())).thenReturn(true);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order result = orderService.create(command);

        assertEquals(quantity, result.getQuantity());
        verify(orderRepository).save(result);
        verify(stockProvider).hasStock(quantity);
    }

    @ParameterizedTest
    @ValueSource(longs = { 1L, 5L, 100L })
    void isNotEnoughStockToCreateOrder(Long quantity) {
        CreateOrderCommand command = new CreateOrderCommand(quantity);

        when(stockProvider.hasStock(command.quantity())).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> orderService.create(command));

        verify(orderRepository, never()).save(any());
        verify(stockProvider).hasStock(quantity);
    }

}
