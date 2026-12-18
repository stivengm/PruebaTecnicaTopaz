package com.example.supportorders.domain.state;

import com.example.supportorders.domain.OrderStatus;

import java.util.Set;

public final class CancelledState implements OrderState {

    @Override
    public OrderStatus status() {
        return OrderStatus.CANCELLED;
    }

    @Override
    public Set<OrderStatus> allowedTransitions() {
        return Set.of();
    }
}
