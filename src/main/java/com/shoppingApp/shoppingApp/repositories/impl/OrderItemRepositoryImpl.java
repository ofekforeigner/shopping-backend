package com.shoppingApp.shoppingApp.repositories.impl;

import com.shoppingApp.shoppingApp.entities.OrderItem;
import com.shoppingApp.shoppingApp.repositories.OrderItemRepository;
import com.shoppingApp.shoppingApp.repositories.mappers.OrderItemMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class OrderItemRepositoryImpl implements OrderItemRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private OrderItemMapper orderItemMapper;

    private static final String TABLE_NAME = "order_items";

    public OrderItemRepositoryImpl(JdbcTemplate jdbcTemplate, OrderItemMapper orderItemMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.orderItemMapper = orderItemMapper;
    }

    @Override
    public OrderItem addOrderItem(OrderItem orderItem) {

        String sql = "INSERT INTO " + TABLE_NAME + " (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS);

            ps.setLong(1, orderItem.getOrderId());
            ps.setLong(2, orderItem.getProductId());
            ps.setInt(3, orderItem.getQuantity());
            ps.setBigDecimal(4, orderItem.getPrice());

            return ps;

        }, keyHolder);

        Number generatedId = keyHolder.getKey();

        if (generatedId == null) {
            throw new IllegalStateException("Failed to retrieve generated order item ID");
        }

        orderItem.setId(generatedId.longValue());

        return orderItem;
    }

    @Override
    public OrderItem getOrderItemById(Long id) {
        String sql = "SELECT * FROM " + TABLE_NAME + " WHERE id = ?";

        try {
            return jdbcTemplate.queryForObject(sql, orderItemMapper, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public List<OrderItem> getOrderItemsByOrderId(Long orderId) {
        String sql = "SELECT * FROM " + TABLE_NAME + " WHERE order_id = ?";

        return jdbcTemplate.query(sql, orderItemMapper, orderId);
    }

    @Override
    public OrderItem getOrderItemByOrderAndProduct(Long orderId, Long productId) {
        String sql = "SELECT * FROM " + TABLE_NAME + " WHERE order_id = ? AND product_id = ?";

        try {
            return jdbcTemplate.queryForObject(sql, orderItemMapper, orderId, productId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public OrderItem updateOrderItem(OrderItem orderItem) {
        String sql = "UPDATE " + TABLE_NAME + " SET quantity = ? WHERE id = ?";

        int rowsAffected = jdbcTemplate.update(sql, orderItem.getQuantity(), orderItem.getId());

        return rowsAffected == 0 ? null : getOrderItemById(orderItem.getId());
    }

    @Override
    public boolean deleteOrderItem(Long itemId) {
        String sql = "DELETE FROM " + TABLE_NAME + " WHERE id = ?";

        return jdbcTemplate.update(sql, itemId) > 0;
    }

    @Override
    public boolean deleteOrderItemsByOrderId(Long orderId) {
        String sql = "DELETE FROM " + TABLE_NAME + " WHERE order_id = ?";

        return jdbcTemplate.update(sql, orderId) > 0;
    }

    @Override
    public BigDecimal calculateOrderTotal(Long orderId) {
        String sql = "SELECT COALESCE(SUM(quantity * price), 0) FROM " + TABLE_NAME + " WHERE order_id = ?";

        return jdbcTemplate.queryForObject(sql, BigDecimal.class, orderId);
    }
}
