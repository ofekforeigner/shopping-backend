package com.shoppingApp.shoppingApp.repositories;

import com.shoppingApp.shoppingApp.entities.OrderItem;

import java.math.BigDecimal;
import java.util.List;

public interface OrderItemRepository {
    OrderItem addOrderItem(OrderItem orderItem);

    OrderItem getOrderItemById(Long id);

    List<OrderItem> getOrderItemsByOrderId(Long orderId);

    OrderItem getOrderItemByOrderAndProduct(
            Long orderId, Long productId);

    OrderItem updateOrderItem(OrderItem orderItem);

    boolean deleteOrderItem(Long itemId);

    boolean deleteOrderItemsByOrderId(Long orderId);

    BigDecimal calculateOrderTotal(Long orderId);
}
