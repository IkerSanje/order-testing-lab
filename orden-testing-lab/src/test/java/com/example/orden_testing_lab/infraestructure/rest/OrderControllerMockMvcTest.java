package com.example.orden_testing_lab.infraestructure.rest;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.orden_testing_lab.application.CreateOrderCommand;
import com.example.orden_testing_lab.application.OrderService;
import com.example.orden_testing_lab.domain.model.Order;

@WebMvcTest(OrderController.class)
public class OrderControllerMockMvcTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    OrderService orderService;

    @ParameterizedTest
    @ValueSource(longs = { 1L, 5L, 100L })
    void createsValidOrder(Long quantity) throws Exception {
        CreateOrderCommand command = new CreateOrderCommand(quantity);

        when(orderService.create(command)).thenReturn(new Order(1L, quantity));

        mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content("""
                { "quantity": %d }
                """.formatted(quantity)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quantity").value(quantity));
    }

    @ParameterizedTest
    @ValueSource(longs = { 0L, -1L })
    void rejectsInvalidsOrder(Long quantity) throws Exception {

        CreateOrderCommand command = new CreateOrderCommand(quantity);

        when(orderService.create(command)).thenThrow(IllegalArgumentException.class);

        mockMvc.perform(post("/orders").contentType(MediaType.APPLICATION_JSON).content("""
                { "quantity": %d }
                """.formatted(quantity)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Quantity must be positive"));

    }

    @Test
    void rejectsRequestWithoutBody() throws Exception {
        mockMvc.perform(post("/orders"))
                .andExpect(status().isBadRequest());
    }

}
