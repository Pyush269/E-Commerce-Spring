package com.payment.service;

import com.payment.dto.PaymentRequest;
import com.payment.dto.WebhookPayload;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentProcessingService {
    
    private final RestTemplate restTemplate;
    
    @Value("${ecommerce.webhook.url}")
    private String webhookUrl;
    
    @Async
    public void processPayment(PaymentRequest request) {
        log.info("💸 Alright, pretending to process payment for order: {}", request.getOrderId());
        
        try {
            // *Dramatic pause* Let's make them wait 3 seconds for realism 😎
            log.info("⏳ Doing some fake banking stuff... *elevator music playing*");
            Thread.sleep(3000);
            
            // BAM! Payment goes through (we're nice like that)
            String paymentStatus = "SUCCESS";
            log.info("🎊 BOOM! Payment approved! Order {} is good to go!", request.getOrderId());
            
            // Time to tell the main app the good news via webhook
            WebhookPayload webhookPayload = new WebhookPayload();
            webhookPayload.setOrderId(request.getOrderId());
            webhookPayload.setStatus(paymentStatus);
            webhookPayload.setPaymentId(request.getPaymentId());
            
            log.info("📞 Calling the main app like 'Yo! Payment went through!'");
            restTemplate.postForObject(webhookUrl, webhookPayload, String.class);
            log.info("✅ Main app got the message. We're done here!");
            
        } catch (InterruptedException e) {
            log.error("😴 Oops, someone woke us up mid-payment: {}", e.getMessage());
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            log.error("💥 Houston, we have a problem calling the webhook: {}", e.getMessage());
        }
    }
}
