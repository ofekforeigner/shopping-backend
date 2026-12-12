package com.shoppingApp.shoppingApp.services.impl;

import com.shoppingApp.shoppingApp.entities.Product;
import com.shoppingApp.shoppingApp.repositories.ProductRepository;
import com.shoppingApp.shoppingApp.services.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {this.productRepository = productRepository;
    }

    @Override
    public Product createProduct(Product product) {
        validateProduct(product);

        return productRepository.createProduct(product);
    }

    @Override
    public Product getProductById(Long id) {
        Product product = productRepository.getProductById(id);

        if (product == null) {
            throw new IllegalArgumentException("Product not found");
        }

        return product;
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.getAllProducts();
    }

    @Override
    public List<Product> searchProductsByName(String name) {
        if (name == null || name.isBlank()) {
            return getAllProducts();
        }

        return productRepository.searchProductsByName(name.trim());
    }

    @Override
    public Product updateProduct(Product product) {
        if (product.getId() == null) {
            throw new IllegalArgumentException("Product ID is required");
        }

        getProductById(product.getId());
        validateProduct(product);

        Product updatedProduct = productRepository.updateProduct(product);

        if (updatedProduct == null) {
            throw new IllegalStateException("Could not update product");
        }

        return updatedProduct;
    }

    @Override
    public boolean updateStock(Long productId, int quantity) {
        getProductById(productId);

        if (quantity == 0) {
            throw new IllegalArgumentException("Stock change cannot be zero");
        }

        boolean updated = productRepository.updateStock(productId, quantity);

        if (!updated) {
            throw new IllegalStateException(
                    "Insufficient stock or invalid stock update"
            );
        }

        return true;
    }

    @Override
    public boolean deleteProduct(Long id) {
        getProductById(id);

        try {
            return productRepository.deleteProduct(id);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("Cannot delete a product that belongs to an existing order");
        }
    }

    private void validateProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product is required");
        }

        if (product.getTitle() == null || product.getTitle().isBlank()) {
            throw new IllegalArgumentException("Product title is required");
        }

        if (product.getPrice() == null || product.getPrice().signum() < 0) {
            throw new IllegalArgumentException("Invalid product price");
        }

        if (product.getStock() == null || product.getStock() < 0) {
            throw new IllegalArgumentException("Invalid product stock");
        }
    }
}
