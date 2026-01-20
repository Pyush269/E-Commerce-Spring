package com.ecommerce.service;

import com.ecommerce.model.Product;
import com.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {
    
    private final ProductRepository productRepository;
    
    public Product createProduct(Product product) {
        log.info("🎉 Yay! Adding a shiny new product: {}", product.getName());
        return productRepository.save(product);
    }
    
    public List<Product> getAllProducts() {
        log.info("📦 Someone wants to see all the goodies we have!");
        return productRepository.findAll();
    }
    
    public Product getProductById(String id) {
        log.info("🔍 Looking for product with id: {}", id);
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Oops! Can't find that product. Did you make up this ID? 🤔"));
    }
    
    public List<Product> searchProducts(String query) {
        log.info("Searching products with query: {}", query);
        return productRepository.findByNameContainingIgnoreCase(query);
    }
    
    public void updateStock(String productId, int quantity) {
        Product product = getProductById(productId);
        int newStock = product.getStock() - quantity;
        
        if (newStock < 0) {
            throw new RuntimeException("Insufficient stock for product: " + product.getName());
        }
        
        product.setStock(newStock);
        productRepository.save(product);
        log.info("Updated stock for product {}: {}", productId, newStock);
    }
}
