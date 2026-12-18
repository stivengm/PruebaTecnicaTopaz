package com.example.supportorders.api.dto;

import com.example.supportorders.domain.Channel;
import com.example.supportorders.domain.Priority;
import com.example.supportorders.domain.SupportCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateSupportOrderRequest(
        @NotBlank(message = "externalReference is required")
        @Size(max = 64, message = "externalReference must have at most 64 characters")
        String externalReference,

        @NotBlank(message = "customerId is required")
        @Size(max = 64, message = "customerId must have at most 64 characters")
        String customerId,

        @NotNull(message = "category is required")
        SupportCategory category,

        @NotBlank(message = "description is required")
        @Size(min = 10, max = 500, message = "description must have between 10 and 500 characters")
        String description,

        @NotNull(message = "channel is required")
        Channel channel,

        Priority priority) {
}
