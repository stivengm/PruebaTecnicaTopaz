package com.example.supportorders.domain.state;

import com.example.supportorders.domain.OrderStatus;

import java.util.EnumSet;
import java.util.Set;

public final class OpenState implements OrderState {

    private static final Set<OrderStatus> ALLOWED =
            Set.copyOf(EnumSet.of(OrderStatus.IN_PROGRESS, OrderStatus.CANCELLED));

    @Override
    public OrderStatus status() {
        return OrderStatus.OPEN;
    }

    @Override
    public Set<OrderStatus> allowedTransitions() {
        return ALLOWED;
    }
}
