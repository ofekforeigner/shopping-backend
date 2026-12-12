package com.shoppingApp.shoppingApp.repositories.impl;

import com.shoppingApp.shoppingApp.entities.Product;
import com.shoppingApp.shoppingApp.repositories.ProductRepository;
import com.shoppingApp.shoppingApp.repositories.mappers.ProductMapper;
import com.shoppingApp.shoppingApp.repositories.mappers.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class ProductRepositoryImpl implements ProductRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ProductMapper productMapper;

    private static final String TABLE_NAME = "products";

    public ProductRepositoryImpl(JdbcTemplate jdbcTemplate, ProductMapper productMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.productMapper = productMapper;
    }

    @Override
    public Product createProduct(Product product) {
        String sql = "INSERT INTO " + TABLE_NAME + " (title, description, image_url, price, stock) VALUES (?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, product.getTitle());
            ps.setString(2, product.getDescription());
            ps.setString(3, product.getImageUrl());
            ps.setBigDecimal(4, product.getPrice());
            ps.setInt(5, product.getStock());

            return ps;

        }, keyHolder);

        Number generatedId = keyHolder.getKey();

        if (generatedId == null) {
            throw new IllegalStateException("Failed to retrieve generated product ID");
        }

        product.setId(generatedId.longValue());

        return product;
    }

    @Override
    public Product getProductById(Long id) {
        String sql = "SELECT * FROM " + TABLE_NAME + " WHERE id = ?";

        try {
            return jdbcTemplate.queryForObject(sql, productMapper, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public List<Product> getAllProducts() {
        String sql = "SELECT * FROM " + TABLE_NAME + " ORDER BY id";

        return jdbcTemplate.query(sql, productMapper);
    }

    @Override
    public List<Product> searchProductsByName(String name) {
        String sql = "SELECT * FROM " + TABLE_NAME + " WHERE LOWER(title) LIKE LOWER(?)";

        return jdbcTemplate.query(sql, productMapper, "%" + name.trim() + "%");
    }

    @Override
    public Product updateProduct(Product product) {
        String sql = "UPDATE " + TABLE_NAME + " SET title = ?, description = ?, image_url = ?, price = ?, stock = ? WHERE id = ?";

        int rowsAffected = jdbcTemplate.update(
                sql,
                product.getTitle(),
                product.getDescription(),
                product.getImageUrl(),
                product.getPrice(),
                product.getStock(),
                product.getId()
        );

        return rowsAffected == 0 ? null : getProductById(product.getId());
    }

    @Override
    public boolean updateStock(Long productId, int quantity) {
        String sql = "UPDATE " + TABLE_NAME + " SET stock = stock + ? WHERE id = ? AND stock + ? >= 0";

        return jdbcTemplate.update(sql, quantity, productId, quantity) > 0;
    }

    @Override
    public boolean deleteProduct(Long id) {
        String sql = "DELETE FROM " + TABLE_NAME + " WHERE id = ?";

        return jdbcTemplate.update(sql, id) > 0;
    }
}
