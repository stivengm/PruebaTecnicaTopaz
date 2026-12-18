package com.example.supportorders.api;

import com.example.supportorders.api.dto.CreateSupportOrderRequest;
import com.example.supportorders.api.dto.PageResponse;
import com.example.supportorders.api.dto.SupportOrderDetailResponse;
import com.example.supportorders.api.dto.SupportOrderSummaryResponse;
import com.example.supportorders.api.dto.UpdateStatusRequest;
import com.example.supportorders.application.SupportOrderService;
import com.example.supportorders.application.port.PageQuery;
import com.example.supportorders.domain.OrderStatus;
import com.example.supportorders.domain.SupportOrder;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Optional;

@RestController
@RequestMapping("/api/support-orders")
@Validated
public class SupportOrderController {

    private final SupportOrderService service;
    private final SupportOrderMapper mapper;

    public SupportOrderController(SupportOrderService service, SupportOrderMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<SupportOrderDetailResponse> create(@Valid @RequestBody CreateSupportOrderRequest request) {
        SupportOrder created = service.create(mapper.toCommand(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(mapper.toDetail(created));
    }

    @GetMapping
    public PageResponse<SupportOrderSummaryResponse> list(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "page must be >= 0") int page,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "size must be >= 1")
            @Max(value = 100, message = "size must be <= 100") int size) {
        return mapper.toPage(service.list(Optional.ofNullable(status), new PageQuery(page, size)));
    }

    @GetMapping("/{id}")
    public SupportOrderDetailResponse get(@PathVariable long id) {
        return mapper.toDetail(service.get(id));
    }

    @PatchMapping("/{id}/status")
    public SupportOrderDetailResponse changeStatus(@PathVariable long id,
                                                   @Valid @RequestBody UpdateStatusRequest request) {
        return mapper.toDetail(service.changeStatus(id, request.status()));
    }
}
