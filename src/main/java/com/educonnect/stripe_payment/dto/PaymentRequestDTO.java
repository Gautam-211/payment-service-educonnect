package com.educonnect.stripe_payment.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentRequestDTO {
    private Long userId;             // Who is making the payment
    private Long courseId;           // If tied to a course
    private Double amount;           // Amount (use Double for consistency with entity)
    private String currency;         // e.g. "INR", "USD"
    private String paymentMethodId;  // Stripe PaymentMethod ID from frontend
}
