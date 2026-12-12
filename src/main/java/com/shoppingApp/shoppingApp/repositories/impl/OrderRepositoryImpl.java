package com.shoppingApp.shoppingApp.repositories.impl;

import com.shoppingApp.shoppingApp.entities.CustomerOrder;
import com.shoppingApp.shoppingApp.entities.enums.OrderStatus;
import com.shoppingApp.shoppingApp.repositories.OrderRepository;
import com.shoppingApp.shoppingApp.repositories.mappers.OrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

@Repository
public class OrderRepositoryImpl implements OrderRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private OrderMapper orderMapper;

    private static final String TABLE_NAME = "orders";

    public OrderRepositoryImpl(
            JdbcTemplate jdbcTemplate,
            OrderMapper orderMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.orderMapper = orderMapper;
    }

    @Override
    public CustomerOrder createOrder(CustomerOrder order) {

        String sql = """
        INSERT INTO orders
        (user_id, order_date, shipping_address, total_price, status)
        VALUES (?, ?, ?, ?, ?)
        """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement ps = connection.prepareStatement(
                    sql,
                    new String[]{"ID"}
            );

            ps.setLong(1, order.getUserId());
            ps.setDate(2, java.sql.Date.valueOf(order.getOrderDate()));
            ps.setString(3, order.getShippingAddress());
            ps.setBigDecimal(4, order.getTotalPrice());
            ps.setString(5, order.getStatus().name());

            return ps;

        }, keyHolder);

        Number generatedId = keyHolder.getKey();

        if (generatedId == null) {
            throw new IllegalStateException(
                    "Failed to generate order ID"
            );
        }

        order.setId(generatedId.longValue());

        return order;
    }

    @Override
    public CustomerOrder getOrderById(Long id) {
        String sql = "SELECT * FROM " + TABLE_NAME + " WHERE id = ?";

        try {
            return jdbcTemplate.queryForObject(sql, orderMapper, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public List<CustomerOrder> getOrdersByUserId(Long userId) {
        String sql = "SELECT * FROM " + TABLE_NAME + " WHERE user_id = ? ORDER BY CASE WHEN status = 'TEMP' THEN 0 ELSE 1 END, order_date DESC";

        return jdbcTemplate.query(sql, orderMapper, userId);
    }

    @Override
    public CustomerOrder getTempOrderByUserId(Long userId) {
        String sql = "SELECT * FROM " + TABLE_NAME + " WHERE user_id = ? AND status = 'TEMP'";

        try {
            return jdbcTemplate.queryForObject(sql, orderMapper, userId);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public CustomerOrder updateOrder(CustomerOrder order) {
        String sql = "UPDATE " + TABLE_NAME + " SET shipping_address = ?, total_price = ? WHERE id = ? AND status = 'TEMP'";

        int rowsAffected = jdbcTemplate.update(sql, order.getShippingAddress(), order.getTotalPrice(), order.getId());

        return rowsAffected == 0 ? null : getOrderById(order.getId());
    }

    @Override
    public boolean updateOrderStatus(Long orderId, OrderStatus status) {
        String sql = "UPDATE " + TABLE_NAME + " SET status = ? WHERE id = ? AND status = 'TEMP'";

        return jdbcTemplate.update(sql, status.name(), orderId) > 0;
    }

    @Override
    public boolean deleteOrder(Long orderId) {
        String sql = "DELETE FROM " + TABLE_NAME + " WHERE id = ? AND status = 'TEMP'";

        return jdbcTemplate.update(sql, orderId) > 0;
    }
}
