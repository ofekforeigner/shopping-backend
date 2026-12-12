package com.shoppingApp.shoppingApp.repositories.impl;

import com.shoppingApp.shoppingApp.entities.User;
import com.shoppingApp.shoppingApp.repositories.UserRepository;
import com.shoppingApp.shoppingApp.repositories.mappers.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class UserRepositoryImpl implements UserRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserMapper userMapper;

    public UserRepositoryImpl(JdbcTemplate jdbcTemplate, UserMapper userMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.userMapper = userMapper;
    }

    private static final String TABLE_NAME = "users";

    @Override
    public User createUser(User user) {
        String sql = "INSERT INTO " + TABLE_NAME + " (first_name, last_name, email, password, " + "phone, country, city) VALUES (?, ?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        PreparedStatementCreator creator = connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, user.getFirstName());
            ps.setString(2, user.getLastName());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPassword());
            ps.setString(5, user.getPhone());
            ps.setString(6, user.getCountry());
            ps.setString(7, user.getCity());

            return ps;
        };

        jdbcTemplate.update(creator, keyHolder);

        Number generatedId = keyHolder.getKey();

        if (generatedId == null) {
            throw new IllegalStateException("Failed to retrieve generated user ID");
        }

        user.setId(generatedId.longValue());

        return user;
    }

    @Override
    public User getUserById(Long id) {
        String sql = "SELECT * FROM " + TABLE_NAME + " WHERE id = ?";

        try {
            return jdbcTemplate.queryForObject(sql, userMapper, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public User getUserByEmail(String email) {
        String sql = "SELECT * FROM " + TABLE_NAME + " WHERE email = ?";

        try {
            return jdbcTemplate.queryForObject(sql, userMapper, email);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public List<User> getAllUsers() {
        String sql = "SELECT * FROM " + TABLE_NAME;

        return jdbcTemplate.query(sql, userMapper);
    }

    @Override
    public User updateUser(User user) {
        String sql = "UPDATE " + TABLE_NAME + " SET first_name = ?, last_name = ?, email = ?, phone = ?, country = ?, city = ? WHERE id = ?";

        int rowsAffected = jdbcTemplate.update(
                sql,
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.getCountry(),
                user.getCity(),
                user.getId()
        );

        return rowsAffected == 0 ? null : getUserById(user.getId());
    }

    @Override
    public boolean deleteUser(Long id) {
        String sql = "DELETE FROM " + TABLE_NAME + " WHERE id = ?";

        return jdbcTemplate.update(sql, id) > 0;
    }
}
