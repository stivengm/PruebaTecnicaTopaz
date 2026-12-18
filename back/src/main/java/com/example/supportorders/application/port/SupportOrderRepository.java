package com.example.supportorders.application.port;

import com.example.supportorders.domain.OrderStatus;
import com.example.supportorders.domain.SupportOrder;

import java.util.Optional;

public interface SupportOrderRepository {

    SupportOrder save(SupportOrder order);

    /** Carga la orden junto con su historial de estados. */
    Optional<SupportOrder> findDetailedById(long id);

    boolean existsActiveByExternalReference(String externalReference);

    PageResult<SupportOrder> findAll(Optional<OrderStatus> status, PageQuery pageQuery);
}
