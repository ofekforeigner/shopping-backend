package com.shoppingApp.shoppingApp.DTO;

import com.shoppingApp.shoppingApp.entities.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record OrderResponse(
        Long id,
        Long userId,
        LocalDate orderDate,
        String shippingAddress,
        BigDecimal totalPrice,
        OrderStatus status,
        List<OrderItemResponse> items
) {}
