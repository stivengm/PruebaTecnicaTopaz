package com.example.supportorders.application;

import com.example.supportorders.domain.Channel;
import com.example.supportorders.domain.Priority;
import com.example.supportorders.domain.SupportCategory;

public record CreateSupportOrderCommand(
        String externalReference,
        String customerId,
        SupportCategory category,
        String description,
        Channel channel,
        Priority priority) {
}
