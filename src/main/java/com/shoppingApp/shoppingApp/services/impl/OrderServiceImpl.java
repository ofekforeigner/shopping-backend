package com.shoppingApp.shoppingApp.services.impl;

import com.shoppingApp.shoppingApp.DTO.OrderItemResponse;
import com.shoppingApp.shoppingApp.DTO.OrderResponse;
import com.shoppingApp.shoppingApp.entities.CustomerOrder;
import com.shoppingApp.shoppingApp.entities.OrderItem;
import com.shoppingApp.shoppingApp.entities.Product;
import com.shoppingApp.shoppingApp.entities.User;
import com.shoppingApp.shoppingApp.entities.enums.OrderStatus;
import com.shoppingApp.shoppingApp.repositories.OrderItemRepository;
import com.shoppingApp.shoppingApp.repositories.OrderRepository;
import com.shoppingApp.shoppingApp.repositories.ProductRepository;
import com.shoppingApp.shoppingApp.repositories.UserRepository;
import com.shoppingApp.shoppingApp.services.OrderItemService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderItemService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;


    public OrderServiceImpl(OrderRepository orderRepository, OrderItemRepository orderItemRepository, ProductRepository productRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public CustomerOrder addProductToOrder(Long userId, Long productId, Integer quantity) {
        validateUser(userId);

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        Product product = getProduct(productId);

        // Get existing TEMP order or create a new one
        CustomerOrder order = orderRepository.getTempOrderByUserId(userId);

        if (order == null) {
            order = createTempOrder(userId);
        }

        // Check whether this product already exists in the order
        OrderItem existingItem = orderItemRepository.getOrderItemByOrderAndProduct(order.getId(), productId);

        // Atomically decrease stock
        changeStock(productId, -quantity);

        if (existingItem != null) {

            int newQuantity = existingItem.getQuantity() + quantity;

            existingItem.setQuantity(newQuantity);

            orderItemRepository.updateOrderItem(existingItem);

        } else {

            OrderItem newItem = new OrderItem();

            newItem.setOrderId(order.getId());
            newItem.setProductId(productId);
            newItem.setQuantity(quantity);

            // Save current product price
            newItem.setPrice(product.getPrice());

            orderItemRepository.addOrderItem(newItem);
        }

        // Recalculate order total
        updateOrderTotal(order);

        return orderRepository.getOrderById(order.getId());
    }

    @Override
    public List<CustomerOrder> getUserOrders(Long userId) {
        validateUser(userId);

        return orderRepository.getOrdersByUserId(userId);
    }

    @Override
    @Transactional
    public CustomerOrder updateShippingAddress(Long userId, Long orderId, String shippingAddress) {
        CustomerOrder order = getUserTempOrder(userId, orderId);

        if (shippingAddress == null || shippingAddress.isBlank()) {
            throw new IllegalArgumentException("Shipping address is required");
        }

        order.setShippingAddress(shippingAddress);

        orderRepository.updateOrder(order);

        return orderRepository.getOrderById(orderId);
    }


    @Override
    @Transactional
    public CustomerOrder updateItemQuantity(Long userId, Long productId, Integer quantity) {
        validateUser(userId);

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        CustomerOrder order = orderRepository.getTempOrderByUserId(userId);

        if (order == null) {
            throw new IllegalStateException("No active order found");
        }

        OrderItem item = orderItemRepository.getOrderItemByOrderAndProduct(order.getId(), productId);

        if (item == null) {
            throw new IllegalArgumentException("Product is not in the order");
        }

        int oldQuantity = item.getQuantity();
        int difference = quantity - oldQuantity;

        if (difference > 0) {

            // Increasing quantity: decrease stock
            changeStock(productId, -difference);

        } else if (difference < 0) {

            // Decreasing quantity: return stock
            changeStock(productId, -difference);
        }

        item.setQuantity(quantity);

        orderItemRepository.updateOrderItem(item);

        updateOrderTotal(order);

        return orderRepository.getOrderById(order.getId());
    }



    @Override
    @Transactional
    public boolean removeProductFromOrder(Long userId, Long productId) {
        validateUser(userId);

        CustomerOrder order = orderRepository.getTempOrderByUserId(userId);

        if (order == null) {
            return false;
        }

        OrderItem item = orderItemRepository.getOrderItemByOrderAndProduct(order.getId(), productId);

        if (item == null) {
            return false;
        }

        // Return product quantity to stock
        changeStock(productId, item.getQuantity());

        // Remove item from order
        orderItemRepository.deleteOrderItem(item.getId());

        // Check if order is empty
        List<OrderItem> remainingItems = orderItemRepository.getOrderItemsByOrderId(order.getId());

        if (remainingItems.isEmpty()) {

            // Delete empty TEMP order
            orderRepository.deleteOrder(order.getId());

        } else {

            // Recalculate total
            updateOrderTotal(order);
        }

        return true;
    }

    @Override
    @Transactional
    public CustomerOrder checkout(Long userId) {

        CustomerOrder order = orderRepository.getTempOrderByUserId(userId);

        if (order == null) {
            throw new IllegalStateException("No active order found");
        }

        if (order.getShippingAddress() == null ||
                order.getShippingAddress().isBlank()) {
            throw new IllegalArgumentException("Shipping address is required before checkout");
        }

        List<OrderItem> items = orderItemRepository.getOrderItemsByOrderId(order.getId());

        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot checkout an empty order");
        }

        order.setTotalPrice(orderItemRepository.calculateOrderTotal(order.getId()));

        order.setStatus(OrderStatus.CLOSE);

        orderRepository.updateOrderStatus(order.getId(), OrderStatus.CLOSE);

        return order;
    }

    @Override
    @Transactional
    public boolean deleteTempOrder(Long userId) {
        validateUser(userId);

        CustomerOrder order = orderRepository.getTempOrderByUserId(userId);

        if (order == null) {
            return false;
        }

        List<OrderItem> items = orderItemRepository.getOrderItemsByOrderId(order.getId());

        // Return all products to stock
        for (OrderItem item : items) {

            boolean updated = productRepository.updateStock(item.getProductId(), item.getQuantity());

            if (!updated) {
                throw new IllegalStateException("Failed to restore product stock");
            }
        }

        // Delete order items
        orderItemRepository.deleteOrderItemsByOrderId(order.getId());

        // Delete TEMP order
        return orderRepository.deleteOrder(order.getId());
    }

    private CustomerOrder createTempOrder(Long userId) {
        CustomerOrder existingOrder = orderRepository.getTempOrderByUserId(userId);

        if (existingOrder != null) {
            return existingOrder;
        }

        CustomerOrder order = new CustomerOrder();

        order.setUserId(userId);
        order.setOrderDate(LocalDate.now());
        order.setShippingAddress("");
        order.setTotalPrice(BigDecimal.ZERO);
        order.setStatus(OrderStatus.TEMP);

        return orderRepository.createOrder(order);
    }

    private void updateOrderTotal(CustomerOrder order) {
        BigDecimal total = orderItemRepository.calculateOrderTotal(order.getId());

        order.setTotalPrice(total);

        orderRepository.updateOrder(order);
    }

    private CustomerOrder getUserTempOrder(Long userId, Long orderId) {
        validateUser(userId);

        CustomerOrder order = orderRepository.getOrderById(orderId);

        if (order == null || !order.getUserId().equals(userId) || order.getStatus() != OrderStatus.TEMP) {
            throw new IllegalArgumentException("Temporary order not found for this user");
        }

        return order;
    }

    private Product getProduct(Long productId) {
        Product product = productRepository.getProductById(productId);

        if (product == null) {
            throw new IllegalArgumentException("Product not found");
        }

        return product;
    }

    private void validateUser(Long userId) {
        if (userRepository.getUserById(userId) == null) {
            throw new IllegalArgumentException("User not found");
        }
    }

    private void changeStock(Long productId, int quantity) {
        boolean updated = productRepository.updateStock(productId, quantity);

        if (!updated) {
            throw new IllegalStateException("Could not update product stock");
        }
    }

    @Override
    public List<OrderResponse> getUserOrdersWithItems(Long userId) {

        List<CustomerOrder> orders = getUserOrders(userId);

        return orders.stream()
                .map(order -> {

                    List<OrderItemResponse> items =
                            orderItemRepository
                                    .getOrderItemsByOrderId(order.getId())
                                    .stream()
                                    .map(item -> {

                                        Product product =
                                                productRepository.getProductById(
                                                        item.getProductId()
                                                );

                                        return new OrderItemResponse(
                                                item.getId(),
                                                item.getProductId(),
                                                product.getTitle(),
                                                product.getImageUrl(),
                                                item.getQuantity(),
                                                item.getPrice()
                                        );
                                    })
                                    .toList();

                    return new OrderResponse(
                            order.getId(),
                            order.getUserId(),
                            order.getOrderDate(),
                            order.getShippingAddress(),
                            order.getTotalPrice(),
                            order.getStatus(),
                            items
                    );
                })
                .toList();
    }
}
