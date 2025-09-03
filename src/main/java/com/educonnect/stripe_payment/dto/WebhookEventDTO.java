package com.educonnect.stripe_payment.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebhookEventDTO {
    private String eventId;
    private String type;     // e.g., payment_intent.succeeded
    private String object;   // The Stripe object type (payment_intent, charge, etc.)
    private String payload;  // Raw event JSON (optional)
}
