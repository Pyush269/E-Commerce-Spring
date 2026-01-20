package com.ecommerce.service;

import com.ecommerce.dto.PaymentRequest;
import com.ecommerce.dto.PaymentWebhookRequest;
import com.ecommerce.model.Order;
import com.ecommerce.model.Payment;
import com.ecommerce.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {
    
    private final PaymentRepository paymentRepository;
    private final OrderService orderService;
    private final RestTemplate restTemplate;
    
    @Value("${payment.service.url}")
    private String paymentServiceUrl;
    
    public Payment createPayment(PaymentRequest request) {
        log.info("💳 Show me the money! Processing payment for order: {}", request.getOrderId());
        
        // Make sure this order is legit and ready for payment
        Order order = orderService.getOrderById(request.getOrderId());
        if (!order.getStatus().equals("CREATED")) {
            throw new RuntimeException("Hold up! This order isn't ready for payment yet. Status: " + order.getStatus() + " 🤷");
        }
        
        // Generate a fancy payment ID (it's basically random but looks official)
        String paymentId = "pay_" + UUID.randomUUID().toString().substring(0, 8);
        
        // Alright, let's get this bread! Creating payment record...
        Payment payment = new Payment(request.getOrderId(), request.getAmount(), "PENDING", paymentId);
        Payment savedPayment = paymentRepository.save(payment);
        
        // Call mock payment service
        try {
            Map<String, Object> paymentData = new HashMap<>();
            paymentData.put("orderId", request.getOrderId());
            paymentData.put("amount", request.getAmount());
            paymentData.put("paymentId", paymentId);
            
            String url = paymentServiceUrl + "/payments/create";
            log.info("Calling payment service at: {}", url);
            restTemplate.postForObject(url, paymentData, String.class);
        } catch (Exception e) {
            log.error("Error calling payment service: {}", e.getMessage());
            // Continue anyway - payment service will still process in background
        }
        
        log.info("Payment created with id: {}", savedPayment.getId());
        return savedPayment;
    }
    
    public void processWebhook(PaymentWebhookRequest webhookRequest) {
        log.info("Processing payment webhook for order: {}", webhookRequest.getOrderId());
        
        // Find payment by order ID
        Payment payment = paymentRepository.findByOrderId(webhookRequest.getOrderId())
                .orElseThrow(() -> new RuntimeException("Payment not found for order: " + webhookRequest.getOrderId()));
        
        // Update payment status
        payment.setStatus(webhookRequest.getStatus());
        paymentRepository.save(payment);
        
        // Update order status based on payment result
        String orderStatus = webhookRequest.getStatus().equals("SUCCESS") ? "PAID" : "FAILED";
        orderService.updateOrderStatus(webhookRequest.getOrderId(), orderStatus);
        
        log.info("Payment webhook processed. Payment status: {}, Order status: {}", 
                webhookRequest.getStatus(), orderStatus);
    }
    
    public Payment getPaymentByOrderId(String orderId) {
        return paymentRepository.findByOrderId(orderId)
                .orElse(null);
    }
}
