package com.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentWebhookRequest {
    
    private String orderId;
    
    private String status; // SUCCESS, FAILED
    
    private String paymentId;
}
