package com.example.supportorders.api.dto;

import com.example.supportorders.domain.OrderStatus;
import com.example.supportorders.domain.Priority;
import com.example.supportorders.domain.SupportCategory;

import java.time.Instant;

public record SupportOrderSummaryResponse(
        Long id,
        String externalReference,
        SupportCategory category,
        Priority priority,
        OrderStatus status,
        Instant createdAt) {
}
