package com.example.supportorders.application;

public class OrderNotFoundException extends RuntimeException {

    private final long orderId;

    public OrderNotFoundException(long orderId) {
        super("Support order %d was not found".formatted(orderId));
        this.orderId = orderId;
    }

    public long getOrderId() {
        return orderId;
    }
}
