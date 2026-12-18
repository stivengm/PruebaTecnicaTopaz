package com.example.supportorders.domain.state;

import com.example.supportorders.domain.InvalidStatusTransitionException;
import com.example.supportorders.domain.OrderStatus;

import java.util.Set;

public sealed interface OrderState permits OpenState, InProgressState, ResolvedState, CancelledState {

    OrderStatus status();

    Set<OrderStatus> allowedTransitions();

    default boolean isFinal() {
        return allowedTransitions().isEmpty();
    }

    default boolean canTransitionTo(OrderStatus target) {
        return allowedTransitions().contains(target);
    }

    default OrderState transitionTo(OrderStatus target) {
        if (!canTransitionTo(target)) {
            throw new InvalidStatusTransitionException(status(), target, allowedTransitions());
        }
        return OrderStates.of(target);
    }
}
