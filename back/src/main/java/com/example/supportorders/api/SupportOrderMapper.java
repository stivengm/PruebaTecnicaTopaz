package com.example.supportorders.api;

import com.example.supportorders.api.dto.CreateSupportOrderRequest;
import com.example.supportorders.api.dto.PageResponse;
import com.example.supportorders.api.dto.SupportOrderDetailResponse;
import com.example.supportorders.api.dto.SupportOrderDetailResponse.StatusChangeResponse;
import com.example.supportorders.api.dto.SupportOrderSummaryResponse;
import com.example.supportorders.application.CreateSupportOrderCommand;
import com.example.supportorders.application.port.PageResult;
import com.example.supportorders.domain.OrderStatus;
import com.example.supportorders.domain.SupportOrder;
import org.springframework.stereotype.Component;

import java.util.Comparator;

@Component
public class SupportOrderMapper {

    public CreateSupportOrderCommand toCommand(CreateSupportOrderRequest request) {
        return new CreateSupportOrderCommand(
                request.externalReference(),
                request.customerId(),
                request.category(),
                request.description(),
                request.channel(),
                request.priority());
    }

    public SupportOrderSummaryResponse toSummary(SupportOrder order) {
        return new SupportOrderSummaryResponse(
                order.getId(),
                order.getExternalReference(),
                order.getCategory(),
                order.getPriority(),
                order.getStatus(),
                order.getCreatedAt());
    }

    public SupportOrderDetailResponse toDetail(SupportOrder order) {
        return new SupportOrderDetailResponse(
                order.getId(),
                order.getExternalReference(),
                order.getCustomerId(),
                order.getCategory(),
                order.getDescription(),
                order.getChannel(),
                order.getPriority(),
                order.getStatus(),
                order.isActive(),
                order.getStatus().state().allowedTransitions().stream()
                        .sorted(Comparator.comparing(OrderStatus::ordinal))
                        .toList(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.getStatusHistory().stream()
                        .map(c -> new StatusChangeResponse(c.getFromStatus(), c.getToStatus(), c.getChangedAt()))
                        .toList());
    }

    public PageResponse<SupportOrderSummaryResponse> toPage(PageResult<SupportOrder> page) {
        PageResult<SupportOrderSummaryResponse> mapped = page.map(this::toSummary);
        return new PageResponse<>(mapped.content(), mapped.page(), mapped.size(),
                mapped.totalElements(), mapped.totalPages());
    }
}
