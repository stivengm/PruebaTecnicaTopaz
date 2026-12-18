package com.example.supportorders.infrastructure.persistence;

import com.example.supportorders.application.port.PageQuery;
import com.example.supportorders.application.port.PageResult;
import com.example.supportorders.application.port.SupportOrderRepository;
import com.example.supportorders.domain.OrderStatus;
import com.example.supportorders.domain.SupportOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
class JpaSupportOrderRepositoryAdapter implements SupportOrderRepository {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));

    private final SpringDataSupportOrderJpaRepository jpa;

    JpaSupportOrderRepositoryAdapter(SpringDataSupportOrderJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public SupportOrder save(SupportOrder order) {
        return jpa.saveAndFlush(order);
    }

    @Override
    public Optional<SupportOrder> findDetailedById(long id) {
        return jpa.findWithHistoryById(id);
    }

    @Override
    public boolean existsActiveByExternalReference(String externalReference) {
        return jpa.existsByActiveReference(externalReference);
    }

    @Override
    public PageResult<SupportOrder> findAll(Optional<OrderStatus> status, PageQuery query) {
        PageRequest pageable = PageRequest.of(query.page(), query.size(), NEWEST_FIRST);
        Page<SupportOrder> page = status
                .map(s -> jpa.findByStatus(s, pageable))
                .orElseGet(() -> jpa.findAll(pageable));
        return new PageResult<>(page.getContent(), page.getNumber(), page.getSize(), page.getTotalElements());
    }
}
