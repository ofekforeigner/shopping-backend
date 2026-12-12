package com.shoppingApp.shoppingApp.services;

import com.shoppingApp.shoppingApp.entities.Favorite;
import com.shoppingApp.shoppingApp.entities.Product;

import java.util.List;

public interface FavoriteService {
    Favorite addFavorite(Long userId, Long productId);

    List<Product> getFavoriteProducts(Long userId);

    boolean removeFavorite(Long userId, Long productId);
}
