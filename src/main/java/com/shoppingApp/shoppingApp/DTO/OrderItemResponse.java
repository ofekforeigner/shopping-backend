package com.shoppingApp.shoppingApp.DTO;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long id,
        Long productId,
        String productTitle,
        String imageUrl,
        Integer quantity,
        BigDecimal price
) {
}
