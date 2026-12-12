package com.shoppingApp.shoppingApp.repositories.mappers;

import com.shoppingApp.shoppingApp.entities.CustomerOrder;
import com.shoppingApp.shoppingApp.entities.enums.OrderStatus;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class OrderMapper implements RowMapper<CustomerOrder> {
    @Override
    public CustomerOrder mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new CustomerOrder(
                rs.getLong("id"),
                rs.getLong("user_id"),
                rs.getDate("order_date").toLocalDate(),
                rs.getString("shipping_address"),
                rs.getBigDecimal("total_price"),
                OrderStatus.valueOf(rs.getString("status"))
        );
    }
}
