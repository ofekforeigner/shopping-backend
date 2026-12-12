package com.shoppingApp.shoppingApp.services.impl;

import com.shoppingApp.shoppingApp.entities.Favorite;
import com.shoppingApp.shoppingApp.entities.Product;
import com.shoppingApp.shoppingApp.repositories.FavoriteRepository;
import com.shoppingApp.shoppingApp.repositories.ProductRepository;
import com.shoppingApp.shoppingApp.repositories.UserRepository;
import com.shoppingApp.shoppingApp.services.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    public FavoriteServiceImpl(FavoriteRepository favoriteRepository, UserRepository userRepository, ProductRepository productRepository) {
        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Override
    public Favorite addFavorite(Long userId, Long productId) {

        // Check if user exists
        if (userRepository.getUserById(userId) == null) {
            throw new IllegalArgumentException("User not found");
        }

        // Check if product exists
        if (productRepository.getProductById(productId) == null) {
            throw new IllegalArgumentException("Product not found");
        }

        // Prevent duplicate favorites
        if (favoriteRepository.isFavorite(userId, productId)) {
            throw new IllegalArgumentException("Product already exists in favorites");
        }

        try {
            return favoriteRepository.addFavorite(userId, productId);
        } catch (DataIntegrityViolationException e) {
            // Protect against duplicate inserts happening concurrently
            throw new IllegalArgumentException("Product already exists in favorites");
        }
    }

    @Override
    public List<Product> getFavoriteProducts(Long userId) {

        if (userRepository.getUserById(userId) == null) {
            throw new IllegalArgumentException("User not found");
        }

        return favoriteRepository.getFavoriteProductsByUserId(userId);
    }

    @Override
    public boolean removeFavorite(Long userId, Long productId) {

        if (userRepository.getUserById(userId) == null) {
            throw new IllegalArgumentException("User not found");
        }

        if (productRepository.getProductById(productId) == null) {
            throw new IllegalArgumentException("Product not found");
        }

        return favoriteRepository.removeFavorite(userId, productId);
    }
}
