package com.payment.controller;

import com.payment.dto.PaymentRequest;
import com.payment.service.PaymentProcessingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {
    
    private final PaymentProcessingService paymentProcessingService;
    
    @PostMapping("/create")
    public ResponseEntity<Map<String, String>> createPayment(@RequestBody PaymentRequest request) {
        log.info("Received payment request: {}", request);
        
        // Start async payment processing
        paymentProcessingService.processPayment(request);
        
        Map<String, String> response = new HashMap<>();
        response.put("status", "PENDING");
        response.put("message", "Payment is being processed");
        response.put("orderId", request.getOrderId());
        response.put("paymentId", request.getPaymentId());
        
        return ResponseEntity.ok(response);
    }
}
