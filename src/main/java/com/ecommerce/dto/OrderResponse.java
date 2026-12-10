package com.ecommerce.dto;

import com.ecommerce.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        Long userId,
        String customerName,
        LocalDateTime orderDate,
        OrderStatus status,
        String shippingAddress,
        List<OrderItemResponse> items,
        BigDecimal totalAmount
) {
}
