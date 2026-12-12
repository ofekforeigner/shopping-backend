package com.shoppingApp.shoppingApp.repositories;

import com.shoppingApp.shoppingApp.entities.Favorite;
import com.shoppingApp.shoppingApp.entities.Product;

import java.util.List;

public interface FavoriteRepository {
    Favorite addFavorite(Long userId, Long productId);

    List<Product> getFavoriteProductsByUserId(Long userId);

    boolean removeFavorite(Long userId, Long productId);

    boolean isFavorite(Long userId, Long productId);
}
