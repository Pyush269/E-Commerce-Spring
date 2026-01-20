package com.ecommerce.webhook;

import com.ecommerce.dto.PaymentWebhookRequest;
import com.ecommerce.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
@Slf4j
public class PaymentWebhookController {
    
    private final PaymentService paymentService;
    
    @PostMapping("/payment")
    public ResponseEntity<Map<String, String>> handlePaymentWebhook(@RequestBody PaymentWebhookRequest request) {
        log.info("🔔 *Ding dong!* Payment webhook at the door: {}", request);
        
        try {
            paymentService.processWebhook(request);
            
            Map<String, String> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Webhook received loud and clear! ✅");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("😱 OH NO! Webhook went kaboom: {}", e.getMessage());
            Map<String, String> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", "Something went wrong: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
