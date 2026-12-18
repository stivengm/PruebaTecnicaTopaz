package com.example.supportorders.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "support_order")
public class SupportOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_reference", nullable = false, length = 64)
    private String externalReference;

    @Column(name = "active_reference", length = 64)
    private String activeReference;

    @Column(name = "customer_id", nullable = false, length = 64)
    private String customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private SupportCategory category;

    @Column(nullable = false, length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private Channel channel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Priority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private OrderStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("changedAt ASC, id ASC")
    private List<StatusChange> statusHistory = new ArrayList<>();

    protected SupportOrder() {

    }

    public static SupportOrder open(String externalReference,
                                    String customerId,
                                    SupportCategory category,
                                    String description,
                                    Channel channel,
                                    Priority priority,
                                    Instant now) {
        SupportOrder order = new SupportOrder();
        order.externalReference = requireText(externalReference, "externalReference");
        order.customerId = requireText(customerId, "customerId");
        order.category = Objects.requireNonNull(category, "category");
        order.description = requireText(description, "description");
        order.channel = Objects.requireNonNull(channel, "channel");
        order.priority = priority != null ? priority : Priority.DEFAULT;
        order.status = OrderStatus.OPEN;
        order.activeReference = order.externalReference;
        order.createdAt = Objects.requireNonNull(now, "now");
        order.updatedAt = now;
        order.statusHistory.add(new StatusChange(order, null, OrderStatus.OPEN, now));
        return order;
    }



    public OrderStatus changeStatus(OrderStatus target, Instant now) {
        Objects.requireNonNull(target, "target");
        OrderStatus previous = this.status;
        this.status = previous.state().transitionTo(target).status();
        this.updatedAt = now;
        if (!this.status.isActive()) {
            this.activeReference = null;
        }
        this.statusHistory.add(new StatusChange(this, previous, this.status, now));
        return previous;
    }

    public boolean isActive() {
        return status.isActive();
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    public Long getId() {
        return id;
    }

    public String getExternalReference() {
        return externalReference;
    }

    public String getCustomerId() {
        return customerId;
    }

    public SupportCategory getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public Channel getChannel() {
        return channel;
    }

    public Priority getPriority() {
        return priority;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public long getVersion() {
        return version;
    }

    public List<StatusChange> getStatusHistory() {
        return Collections.unmodifiableList(statusHistory);
    }
}
