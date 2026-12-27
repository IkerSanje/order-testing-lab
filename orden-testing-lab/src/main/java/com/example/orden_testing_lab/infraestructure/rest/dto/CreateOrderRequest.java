package com.example.orden_testing_lab.infraestructure.rest.dto;

import com.example.orden_testing_lab.application.CreateOrderCommand;

public record CreateOrderRequest(Long quantity) {

    public CreateOrderCommand toDomain(Long quantity){
        return new CreateOrderCommand(quantity);
    }

}
