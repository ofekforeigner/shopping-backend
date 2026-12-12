package com.shoppingApp.shoppingApp.repositories.impl;

import com.shoppingApp.shoppingApp.entities.Favorite;
import com.shoppingApp.shoppingApp.entities.Product;
import com.shoppingApp.shoppingApp.repositories.FavoriteRepository;
import com.shoppingApp.shoppingApp.repositories.mappers.FavoriteMapper;
import com.shoppingApp.shoppingApp.repositories.mappers.ProductMapper;
import com.shoppingApp.shoppingApp.repositories.mappers.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class FavoriteRepositoryImpl implements FavoriteRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private ProductMapper productMapper;

    private static final String TABLE_NAME = "favorites";

    public FavoriteRepositoryImpl(JdbcTemplate jdbcTemplate, FavoriteMapper favoriteMapper, ProductMapper productMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.favoriteMapper = favoriteMapper;
        this.productMapper = productMapper;
    }

    @Override
    public Favorite addFavorite(Long userId, Long productId) {
        if (isFavorite(userId, productId)) {
            return null;
        }

        String sql = "INSERT INTO " + TABLE_NAME + " (user_id, product_id) VALUES (?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS);

            ps.setLong(1, userId);
            ps.setLong(2, productId);

            return ps;

        }, keyHolder);

        Number generatedId = keyHolder.getKey();

        if (generatedId == null) {
            throw new IllegalStateException("Failed to retrieve generated favorite ID");
        }

        return new Favorite(generatedId.longValue(), userId, productId);
    }

    @Override
    public List<Product> getFavoriteProductsByUserId(Long userId) {
        String sql = "SELECT p.* FROM products p INNER JOIN favorites f ON p.id = f.product_id WHERE f.user_id = ? ORDER BY f.id";

        return jdbcTemplate.query(sql, productMapper, userId);
    }

    @Override
    public boolean removeFavorite(Long userId, Long productId) {
        String sql = "DELETE FROM " + TABLE_NAME + " WHERE user_id = ? AND product_id = ?";

        return jdbcTemplate.update(sql, userId, productId) > 0;
    }

    @Override
    public boolean isFavorite(Long userId, Long productId) {
        String sql = "SELECT COUNT(*) FROM " + TABLE_NAME + " WHERE user_id = ? AND product_id = ?";

        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId, productId);

        return count != null && count > 0;
    }
}
