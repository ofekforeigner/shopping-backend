package com.shoppingApp.shoppingApp.services;

import com.shoppingApp.shoppingApp.entities.Product;

import java.util.List;

public interface ProductService {
    Product createProduct(Product product);

    Product getProductById(Long id);

    List<Product> getAllProducts();

    List<Product> searchProductsByName(String name);

    Product updateProduct(Product product);

    boolean updateStock(Long productId, int quantity);

    boolean deleteProduct(Long id);
}
