package com.example.orders.domain;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository repository;
    private final Clock clock;

    public OrderService(OrderRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public CustomerOrder create(String customerReference, BigDecimal amount) {
        return repository.save(new CustomerOrder(
                UUID.randomUUID(),
                customerReference.strip(),
                amount,
                OrderStatus.RECEIVED,
                // PostgreSQL stores microseconds; truncate so the create and read responses match.
                Instant.now(clock).truncatedTo(ChronoUnit.MICROS)));
    }

    @Transactional(readOnly = true)
    public Optional<CustomerOrder> find(UUID id) {
        return repository.findById(id);
    }
}
