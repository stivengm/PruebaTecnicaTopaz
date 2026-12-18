package com.example.supportorders.domain;

import com.example.supportorders.domain.state.OrderState;
import com.example.supportorders.domain.state.OrderStates;

public enum OrderStatus {
    OPEN,
    IN_PROGRESS,
    RESOLVED,
    CANCELLED;

    public OrderState state() {
        return OrderStates.of(this);
    }

    public boolean isActive() {
        return !state().isFinal();
    }
}
