package com.example.supportorders.domain;

import java.util.Set;

public class InvalidStatusTransitionException extends RuntimeException {

    private final OrderStatus from;
    private final OrderStatus to;
    private final Set<OrderStatus> allowed;

    public InvalidStatusTransitionException(OrderStatus from, OrderStatus to, Set<OrderStatus> allowed) {
        super(allowed.isEmpty()
                ? "Transition from %s to %s is not allowed: %s is a final status".formatted(from, to, from)
                : "Transition from %s to %s is not allowed. Allowed: %s".formatted(from, to,
                        allowed.stream().sorted().toList()));
        this.from = from;
        this.to = to;
        this.allowed = Set.copyOf(allowed);
    }

    public OrderStatus getFrom() {
        return from;
    }

    public OrderStatus getTo() {
        return to;
    }

    public Set<OrderStatus> getAllowed() {
        return allowed;
    }
}
