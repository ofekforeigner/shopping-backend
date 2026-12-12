package com.shoppingApp.shoppingApp.controllers;

import com.shoppingApp.shoppingApp.entities.Favorite;
import com.shoppingApp.shoppingApp.entities.Product;
import com.shoppingApp.shoppingApp.entities.User;
import com.shoppingApp.shoppingApp.services.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
@CrossOrigin(origins = "http://localhost:5173")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    // Get logged-in user's favorites
    @GetMapping
    public ResponseEntity<List<Product>> getFavorites() {
        User user = getAuthenticatedUser();

        return ResponseEntity.ok(favoriteService.getFavoriteProducts(user.getId()));
    }

    // Add product to favorites
    @PostMapping("/{productId}")
    public ResponseEntity<Favorite> addFavorite(@PathVariable Long productId) {
        User user = getAuthenticatedUser();

        Favorite favorite = favoriteService.addFavorite(
                user.getId(),
                productId
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(favorite);
    }

    // Remove product from favorites
    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> removeFavorite(@PathVariable Long productId) {
        User user = getAuthenticatedUser();

        boolean removed = favoriteService.removeFavorite(user.getId(), productId);

        if (!removed) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    // Extract authenticated user from SecurityContext
    private User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        return (User) authentication.getPrincipal();
    }
}
