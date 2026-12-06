package com.example.orders.web;

import com.example.orders.domain.CustomerOrder;
import com.example.orders.domain.OrderService;
import com.example.orders.domain.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    private static final UUID ID = UUID.fromString("2fcb0e8a-8351-4d63-a620-b743542e75c0");
    private static final Instant CREATED_AT = Instant.parse("2026-11-30T12:00:00Z");

    @Autowired
    MockMvc mvc;

    @MockitoBean
    OrderService orders;

    @Test
    void createsAnOrder() throws Exception {
        when(orders.create("customer-42", new BigDecimal("19.95"))).thenReturn(new CustomerOrder(
                ID, "customer-42", new BigDecimal("19.95"), OrderStatus.RECEIVED, CREATED_AT));

        mvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerReference": "customer-42",
                                  "amount": 19.95
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/orders/" + ID))
                .andExpect(jsonPath("$.id").value(ID.toString()))
                .andExpect(jsonPath("$.status").value("RECEIVED"))
                .andExpect(jsonPath("$.createdAt").value("2026-11-30T12:00:00Z"));
    }

    @Test
    void returnsAnExistingOrder() throws Exception {
        when(orders.find(ID)).thenReturn(Optional.of(new CustomerOrder(
                ID, "customer-42", new BigDecimal("19.95"), OrderStatus.RECEIVED, CREATED_AT)));

        mvc.perform(get("/api/orders/{id}", ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerReference").value("customer-42"))
                .andExpect(jsonPath("$.amount").value(19.95));
    }

    @Test
    void returnsNotFoundForAnUnknownOrder() throws Exception {
        when(orders.find(any(UUID.class))).thenReturn(Optional.empty());

        mvc.perform(get("/api/orders/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsAnInvalidOrder() throws Exception {
        mvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "customerReference": " ", "amount": 0 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));

        verifyNoInteractions(orders);
    }
}
