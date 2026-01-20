package com.ecommerce.service;

import com.ecommerce.model.CartItem;
import com.ecommerce.model.Order;
import com.ecommerce.model.OrderItem;
import com.ecommerce.model.Product;
import com.ecommerce.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final ProductService productService;
    
    @Transactional
    public Order createOrder(String userId) {
        log.info("💰 Ka-ching! Someone's ready to throw money at us! Order time for user: {}", userId);
        
        // Let's see what goodies they want
        List<CartItem> cartItems = cartService.getCartItems(userId);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Bruh, your cart is empty! Add something first! 🛒💨");
        }
        
        // Calculate total and create order items
        double totalAmount = 0.0;
        List<OrderItem> orderItems = new ArrayList<>();
        
        for (CartItem cartItem : cartItems) {
            Product product = productService.getProductById(cartItem.getProductId());
            
            // Reality check: do we actually have enough stuff?
            if (product.getStock() < cartItem.getQuantity()) {
                throw new RuntimeException("OOPS! Not enough " + product.getName() + "! We've only got " 
                        + product.getStock() + " but you want " + cartItem.getQuantity() + ". Someone else probably snatched them! 😭");
            }
            
            // Create order item
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(product.getPrice());
            orderItems.add(orderItem);
            
            totalAmount += product.getPrice() * cartItem.getQuantity();
        }
        
        // Create order
        Order order = new Order(userId, totalAmount, "CREATED");
        order.setItems(orderItems);
        Order savedOrder = orderRepository.save(order);
        
        // Update product stock
        for (CartItem cartItem : cartItems) {
            productService.updateStock(cartItem.getProductId(), cartItem.getQuantity());
        }
        
        // Clear cart
        cartService.clearCart(userId);
        
        log.info("Order created successfully with id: {}", savedOrder.getId());
        return savedOrder;
    }
    
    public Order getOrderById(String orderId) {
        log.info("Fetching order by id: {}", orderId);
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));
    }
    
    public List<Order> getUserOrders(String userId) {
        log.info("Fetching orders for user: {}", userId);
        return orderRepository.findByUserId(userId);
    }
    
    public void updateOrderStatus(String orderId, String status) {
        log.info("Updating order {} status to {}", orderId, status);
        Order order = getOrderById(orderId);
        order.setStatus(status);
        orderRepository.save(order);
    }
}
