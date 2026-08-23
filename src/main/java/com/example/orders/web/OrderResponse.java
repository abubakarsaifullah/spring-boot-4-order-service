package com.example.orders.web;

import com.example.orders.domain.CustomerOrder;
import com.example.orders.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        String customerReference,
        BigDecimal amount,
        OrderStatus status,
        Instant createdAt) {

    public static OrderResponse from(CustomerOrder order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomerReference(),
                order.getAmount(),
                order.getStatus(),
                order.getCreatedAt());
    }
}
