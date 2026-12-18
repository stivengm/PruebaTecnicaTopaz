package com.example.supportorders.infrastructure.persistence;

import com.example.supportorders.domain.OrderStatus;
import com.example.supportorders.domain.SupportOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

interface SpringDataSupportOrderJpaRepository extends JpaRepository<SupportOrder, Long> {

    @EntityGraph(attributePaths = "statusHistory")
    @Query("select o from SupportOrder o where o.id = :id")
    Optional<SupportOrder> findWithHistoryById(@Param("id") Long id);

    boolean existsByActiveReference(String activeReference);

    Page<SupportOrder> findByStatus(OrderStatus status, Pageable pageable);
}
