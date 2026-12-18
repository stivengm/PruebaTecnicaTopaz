package com.example.supportorders.domain.state;

import com.example.supportorders.domain.OrderStatus;

import java.util.EnumSet;
import java.util.Set;

public final class InProgressState implements OrderState {

    private static final Set<OrderStatus> ALLOWED =
            Set.copyOf(EnumSet.of(OrderStatus.RESOLVED, OrderStatus.CANCELLED));

    @Override
    public OrderStatus status() {
        return OrderStatus.IN_PROGRESS;
    }

    @Override
    public Set<OrderStatus> allowedTransitions() {
        return ALLOWED;
    }
}
