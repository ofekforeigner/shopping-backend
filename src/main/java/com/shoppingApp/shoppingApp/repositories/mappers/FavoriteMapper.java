package com.shoppingApp.shoppingApp.repositories.mappers;

import com.shoppingApp.shoppingApp.entities.Favorite;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class FavoriteMapper implements RowMapper<Favorite> {
    @Override
    public Favorite mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Favorite(
                rs.getLong("id"),
                rs.getLong("shopping_id"),
                rs.getLong("favorite_id"));
    }
}
