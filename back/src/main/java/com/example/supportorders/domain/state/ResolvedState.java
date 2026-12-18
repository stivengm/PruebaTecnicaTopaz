package com.example.supportorders.domain.state;

import com.example.supportorders.domain.OrderStatus;

import java.util.Set;

public final class ResolvedState implements OrderState {

    @Override
    public OrderStatus status() {
        return OrderStatus.RESOLVED;
    }

    @Override
    public Set<OrderStatus> allowedTransitions() {
        return Set.of();
    }
}
