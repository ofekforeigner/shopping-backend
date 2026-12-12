package com.shoppingApp.shoppingApp.repositories;

import com.shoppingApp.shoppingApp.entities.CustomerOrder;
import com.shoppingApp.shoppingApp.entities.enums.OrderStatus;

import java.util.List;

public interface OrderRepository {
    CustomerOrder createOrder(CustomerOrder order);

    CustomerOrder getOrderById(Long id);

    List<CustomerOrder> getOrdersByUserId(Long userId);

    CustomerOrder getTempOrderByUserId(Long userId);

    CustomerOrder updateOrder(CustomerOrder order);

    boolean updateOrderStatus(Long orderId, OrderStatus status);

    boolean deleteOrder(Long orderId);
}
