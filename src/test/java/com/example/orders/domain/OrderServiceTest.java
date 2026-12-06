package com.example.orders.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    private static final Instant NOW = Instant.parse("2026-11-30T12:00:00Z");

    @Mock
    OrderRepository repository;

    OrderService service;

    @BeforeEach
    void setUp() {
        service = new OrderService(repository, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void createsAReceivedOrderWithTrimmedReference() {
        when(repository.save(any(CustomerOrder.class))).thenAnswer(call -> call.getArgument(0));

        CustomerOrder order = service.create("  customer-42 ", new BigDecimal("19.95"));

        ArgumentCaptor<CustomerOrder> saved = ArgumentCaptor.forClass(CustomerOrder.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue()).isSameAs(order);
        assertThat(order.getId()).isNotNull();
        assertThat(order.getCustomerReference()).isEqualTo("customer-42");
        assertThat(order.getAmount()).isEqualByComparingTo("19.95");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.RECEIVED);
        assertThat(order.getCreatedAt()).isEqualTo(NOW);
    }

    @Test
    void findsAnExistingOrder() {
        UUID id = UUID.randomUUID();
        CustomerOrder stored = new CustomerOrder(
                id, "customer-7", BigDecimal.TEN, OrderStatus.PROCESSING, NOW);
        when(repository.findById(id)).thenReturn(Optional.of(stored));

        assertThat(service.find(id)).containsSame(stored);
    }

    @Test
    void returnsEmptyForAnUnknownOrder() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThat(service.find(id)).isEmpty();
    }
}
