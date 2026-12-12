package com.shoppingApp.shoppingApp.services;

import com.shoppingApp.shoppingApp.DTO.OrderResponse;
import com.shoppingApp.shoppingApp.entities.CustomerOrder;

import java.util.List;

public interface OrderItemService {
    CustomerOrder addProductToOrder(Long userId, Long productId, Integer quantity);

    List<CustomerOrder> getUserOrders(Long userId);

    CustomerOrder updateShippingAddress(Long userId, Long orderId, String shippingAddress);

    CustomerOrder updateItemQuantity(Long userId, Long productId, Integer quantity);

    boolean removeProductFromOrder(Long userId, Long productId);

    CustomerOrder checkout(Long userId);

    boolean deleteTempOrder(Long userId);

    List<OrderResponse> getUserOrdersWithItems(Long userId);
}
