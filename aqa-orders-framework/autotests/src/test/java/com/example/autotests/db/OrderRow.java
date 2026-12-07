package com.example.autotests.db;

import com.example.autotests.model.OrderStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record OrderRow(UUID id, String customerId, BigDecimal total, OrderStatus status, OffsetDateTime createdAt) {
}
