package com.shoppingApp.shoppingApp.controllers;

import com.shoppingApp.shoppingApp.DTO.OrderResponse;
import com.shoppingApp.shoppingApp.DTO.QuantityRequest;
import com.shoppingApp.shoppingApp.DTO.ShippingAddressRequest;
import com.shoppingApp.shoppingApp.entities.CustomerOrder;
import com.shoppingApp.shoppingApp.entities.User;
import com.shoppingApp.shoppingApp.services.OrderItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:5173")
public class OrderController {

    @Autowired
    private OrderItemService orderService;

    public OrderController(OrderItemService orderService) {
        this.orderService = orderService;
    }

    // Get all orders of the authenticated user
    @GetMapping
    public List<OrderResponse> getUserOrders() {

        User user = getAuthenticatedUser();

        return orderService.getUserOrdersWithItems(user.getId());
    }

    // Add a product to the TEMP order
    @PostMapping("/items/{productId}")
    public ResponseEntity<CustomerOrder> addProductToOrder(@PathVariable Long productId, @RequestBody QuantityRequest request) {
        User user = getAuthenticatedUser();

        CustomerOrder order = orderService.addProductToOrder(user.getId(), productId, request.quantity());

        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    // Update the quantity of a product in the TEMP order
    @PutMapping("/items/{productId}")
    public ResponseEntity<CustomerOrder> updateItemQuantity(@PathVariable Long productId, @RequestBody QuantityRequest request) {
        User user = getAuthenticatedUser();

        CustomerOrder order = orderService.updateItemQuantity(user.getId(), productId, request.quantity());

        return ResponseEntity.ok(order);
    }

    // Remove a product from the TEMP order
    @DeleteMapping("/items/{productId}")
    public ResponseEntity<Void> removeProductFromOrder(@PathVariable Long productId) {
        User user = getAuthenticatedUser();

        boolean removed = orderService.removeProductFromOrder(user.getId(), productId);

        if (!removed) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    // Update shipping address
    @PutMapping("/{orderId}/shipping-address")
    public ResponseEntity<CustomerOrder> updateShippingAddress(@PathVariable Long orderId, @RequestBody ShippingAddressRequest request) {
        User user = getAuthenticatedUser();

        CustomerOrder updatedOrder = orderService.updateShippingAddress(user.getId(), orderId, request.shippingAddress());

        return ResponseEntity.ok(updatedOrder);
    }

    // Checkout - close the TEMP order
    @PostMapping("/checkout")
    public ResponseEntity<CustomerOrder> checkout() {
        User user = getAuthenticatedUser();

        CustomerOrder closedOrder = orderService.checkout(user.getId());

        return ResponseEntity.ok(closedOrder);
    }

    // Delete the TEMP order
    @DeleteMapping("/temp")
    public ResponseEntity<Void> deleteTempOrder() {
        User user = getAuthenticatedUser();

        boolean deleted = orderService.deleteTempOrder(user.getId());

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    // Get the currently authenticated user from JWT authentication
    private User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        return (User) authentication.getPrincipal();
    }
}
