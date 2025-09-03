package com.educonnect.stripe_payment.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponseDTO {
    private Long id;                 // Our DB ID
    private String paymentIntentId;  // Stripe PaymentIntent ID
    private String status;           // succeeded, pending, failed
    private String clientSecret;     // Needed for frontend (only during init)
    private Double amount;           // Confirmed amount
    private String currency;
}
