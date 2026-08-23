package com.example.orders.web;

import com.example.orders.domain.CustomerOrder;
import com.example.orders.domain.OrderRepository;
import com.example.orders.domain.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    OrderRepository repository;

    @MockitoBean
    java.time.Clock clock;

    @Test
    void createsAnOrder() throws Exception {
        UUID id = UUID.fromString("2fcb0e8a-8351-4d63-a620-b743542e75c0");
        when(clock.instant()).thenReturn(Instant.parse("2026-08-15T12:00:00Z"));
        when(clock.getZone()).thenReturn(java.time.ZoneOffset.UTC);
        when(repository.save(any(CustomerOrder.class))).thenReturn(new CustomerOrder(
                id,
                "customer-42",
                new BigDecimal("19.95"),
                OrderStatus.RECEIVED,
                Instant.parse("2026-08-15T12:00:00Z")));

        mvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerReference": "customer-42",
                                  "amount": 19.95
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/orders/" + id))
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.status").value("RECEIVED"));
    }
}
