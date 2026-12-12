package com.shoppingApp.shoppingApp.services.impl;

import com.shoppingApp.shoppingApp.entities.CustomerOrder;
import com.shoppingApp.shoppingApp.entities.OrderItem;
import com.shoppingApp.shoppingApp.entities.User;
import com.shoppingApp.shoppingApp.entities.enums.OrderStatus;
import com.shoppingApp.shoppingApp.repositories.OrderItemRepository;
import com.shoppingApp.shoppingApp.repositories.OrderRepository;
import com.shoppingApp.shoppingApp.repositories.ProductRepository;
import com.shoppingApp.shoppingApp.repositories.UserRepository;
import com.shoppingApp.shoppingApp.services.UserService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User registerUser(User user) {

        if (userRepository.getUserByEmail(user.getEmail()) != null) {
            throw new IllegalArgumentException("Email already exists");
        }

        String encodedPassword = passwordEncoder.encode(user.getPassword());

        user.setPassword(encodedPassword);

        return userRepository.createUser(user);
    }

    @Override
    public User loginUser(String email, String password) {

        User user = userRepository.getUserByEmail(email);

        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        return user;
    }

    @Override
    public User getUserById(Long id) {
        User user = userRepository.getUserById(id);

        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        return user;
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.getAllUsers();
    }

    @Override
    public User updateUser(User user) {
        User existingUser = userRepository.getUserById(user.getId());

        if (existingUser == null) {
            throw new IllegalArgumentException("User not found");
        }

        if (user.getFirstName() == null || user.getFirstName().isBlank()) {
            throw new IllegalArgumentException("First name is required");
        }

        if (user.getLastName() == null || user.getLastName().isBlank()) {
            throw new IllegalArgumentException("Last name is required");
        }

        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        existingUser.setFirstName(user.getFirstName());
        existingUser.setLastName(user.getLastName());
        existingUser.setEmail(user.getEmail());
        existingUser.setPhone(user.getPhone());
        existingUser.setCountry(user.getCountry());
        existingUser.setCity(user.getCity());

        userRepository.updateUser(existingUser);

        return existingUser;
    }

    @Override
    @Transactional
    public boolean deleteUser(Long userId) {

        User user = userRepository.getUserById(userId);

        if (user == null) {
            return false;
        }

        // Get all user's orders
        List<CustomerOrder> orders = orderRepository.getOrdersByUserId(userId);

        // Return stock only for TEMP orders
        for (CustomerOrder order : orders) {

            if (order.getStatus() == OrderStatus.TEMP) {

                List<OrderItem> items = orderItemRepository.getOrderItemsByOrderId(order.getId());

                for (OrderItem item : items) {

                    productRepository.updateStock(item.getProductId(), item.getQuantity());
                }
            }
        }

        // Delete user.
        // Database CASCADE will delete favorites, orders and order_items.
        return userRepository.deleteUser(userId);
    }
}
