package com.example.orden_testing_lab.domain.model;

public class Order {

    private Long id;
    private Long quantity;

    public Order(Long quantity) {
        this(null, quantity);
    }

    public Order(Long id, Long quantity) {
        isValidOrder(quantity);
        this.id = id;
        this.quantity = quantity;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getQuantity() {
        return quantity;
    }
    
    public boolean isValidOrder(Long quantity){
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        return true;
    }
}
