package com.example.supportorders.api.dto;

import com.example.supportorders.domain.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(
        @NotNull(message = "status is required")
        OrderStatus status) {
}
