package com.example.supportorders.api.dto;

import com.example.supportorders.domain.Channel;
import com.example.supportorders.domain.OrderStatus;
import com.example.supportorders.domain.Priority;
import com.example.supportorders.domain.SupportCategory;

import java.time.Instant;
import java.util.List;

public record SupportOrderDetailResponse(
        Long id,
        String externalReference,
        String customerId,
        SupportCategory category,
        String description,
        Channel channel,
        Priority priority,
        OrderStatus status,
        boolean active,
        List<OrderStatus> allowedTransitions,
        Instant createdAt,
        Instant updatedAt,
        List<StatusChangeResponse> statusHistory) {

    public record StatusChangeResponse(OrderStatus from, OrderStatus to, Instant changedAt) {
    }
}
