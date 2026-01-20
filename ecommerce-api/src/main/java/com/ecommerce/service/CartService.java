package com.ecommerce.service;

import com.ecommerce.dto.AddToCartRequest;
import com.ecommerce.dto.CartItemResponse;
import com.ecommerce.model.CartItem;
import com.ecommerce.model.Product;
import com.ecommerce.repository.CartItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartService {
    
    private final CartItemRepository cartItemRepository;
    private final ProductService productService;
    
    public CartItem addToCart(AddToCartRequest request) {
        log.info("🛒 Cha-ching! Adding {} to cart (someone's going shopping!)", request.getProductId());
        
        // Let's see if this thing actually exists and we have enough of it
        Product product = productService.getProductById(request.getProductId());
        if (product.getStock() < request.getQuantity()) {
            throw new RuntimeException("Whoa there! We only have " + product.getStock() + " left. You're trying to buy too many! 😅");
        }
        
        // Check if item already exists in cart
        Optional<CartItem> existingItem = cartItemRepository
                .findByUserIdAndProductId(request.getUserId(), request.getProductId());
        
        if (existingItem.isPresent()) {
            // Oh, you want MORE of this? Greedy! 😏
            CartItem cartItem = existingItem.get();
            int newQuantity = cartItem.getQuantity() + request.getQuantity();
            
            if (product.getStock() < newQuantity) {
                throw new RuntimeException("Slow down champ! We only have " + product.getStock() + " in stock!");
            }
            
            cartItem.setQuantity(newQuantity);
            log.info("📈 Cart updated! Now you have {} of these beauties", newQuantity);
            return cartItemRepository.save(cartItem);
        } else {
            // First time adding this? Nice choice! 👌
            CartItem cartItem = new CartItem();
            cartItem.setUserId(request.getUserId());
            cartItem.setProductId(request.getProductId());
            cartItem.setQuantity(request.getQuantity());
            log.info("✨ Fresh cart item created!");
            return cartItemRepository.save(cartItem);
        }
    }
    
    public List<CartItemResponse> getUserCart(String userId) {
        log.info("Fetching cart for user: {}", userId);
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        
        return cartItems.stream().map(item -> {
            Product product = productService.getProductById(item.getProductId());
            CartItemResponse response = new CartItemResponse();
            response.setId(item.getId());
            response.setProductId(item.getProductId());
            response.setQuantity(item.getQuantity());
            response.setProduct(product);
            return response;
        }).collect(Collectors.toList());
    }
    
    @Transactional
    public void clearCart(String userId) {
        log.info("Clearing cart for user: {}", userId);
        cartItemRepository.deleteByUserId(userId);
    }
    
    public List<CartItem> getCartItems(String userId) {
        return cartItemRepository.findByUserId(userId);
    }
}
