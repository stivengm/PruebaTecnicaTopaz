package com.example.supportorders.domain.state;

import com.example.supportorders.domain.OrderStatus;

import java.util.EnumMap;
import java.util.Map;

public final class OrderStates {

    private static final Map<OrderStatus, OrderState> STATES = new EnumMap<>(OrderStatus.class);

    static {
        register(new OpenState());
        register(new InProgressState());
        register(new ResolvedState());
        register(new CancelledState());
    }

    private OrderStates() {
    }

    private static void register(OrderState state) {
        STATES.put(state.status(), state);
    }

    public static OrderState of(OrderStatus status) {
        OrderState state = STATES.get(status);
        if (state == null) {
            throw new IllegalStateException("No state registered for " + status);
        }
        return state;
    }
}
