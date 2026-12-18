package com.example.supportorders.application;

import com.example.supportorders.application.port.PageQuery;
import com.example.supportorders.application.port.PageResult;
import com.example.supportorders.application.port.SupportOrderRepository;
import com.example.supportorders.domain.OrderStatus;
import com.example.supportorders.domain.SupportOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Optional;

@Service
public class SupportOrderService {

    private static final Logger log = LoggerFactory.getLogger(SupportOrderService.class);

    private final SupportOrderRepository repository;
    private final Clock clock;

    public SupportOrderService(SupportOrderRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public SupportOrder create(CreateSupportOrderCommand command) {
        String externalReference = command.externalReference().trim();
        if (repository.existsActiveByExternalReference(externalReference)) {
            log.warn("Rejected support order: active order already exists externalReference={}", externalReference);
            throw new DuplicateActiveOrderException(externalReference);
        }

        SupportOrder order = SupportOrder.open(
                externalReference,
                command.customerId(),
                command.category(),
                command.description(),
                command.channel(),
                command.priority(),
                clock.instant());

        SupportOrder saved;
        try {
            saved = repository.save(order);
        } catch (DataIntegrityViolationException e) {
            log.warn("Rejected support order by unique constraint externalReference={}", externalReference);
            throw new DuplicateActiveOrderException(externalReference);
        }

        log.info("Support order created id={} externalReference={} category={} priority={} channel={}",
                saved.getId(), saved.getExternalReference(), saved.getCategory(), saved.getPriority(), saved.getChannel());
        return saved;
    }

    @Transactional(readOnly = true)
    public PageResult<SupportOrder> list(Optional<OrderStatus> status, PageQuery pageQuery) {
        return repository.findAll(status, pageQuery);
    }

    @Transactional(readOnly = true)
    public SupportOrder get(long id) {
        return repository.findDetailedById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }

    @Transactional
    public SupportOrder changeStatus(long id, OrderStatus target) {
        SupportOrder order = repository.findDetailedById(id).orElseThrow(() -> new OrderNotFoundException(id));
        OrderStatus previous = order.changeStatus(target, clock.instant());
        SupportOrder saved = repository.save(order);
        log.info("Support order status changed id={} from={} to={}", saved.getId(), previous, saved.getStatus());
        return saved;
    }
}
