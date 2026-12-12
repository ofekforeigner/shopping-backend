package com.shoppingApp.shoppingApp.repositories.mappers;

import com.shoppingApp.shoppingApp.entities.Product;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class ProductMapper implements RowMapper<Product> {
    @Override
    public Product mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Product(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getString("image_url"),
                rs.getBigDecimal("price"),
                rs.getInt("stock")
        );
    }
}
