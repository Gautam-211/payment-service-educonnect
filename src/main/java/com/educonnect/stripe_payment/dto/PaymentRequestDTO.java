package com.educonnect.stripe_payment.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentRequestDTO {

    @NotNull(message = "User ID is required")
    private Long userId;             // Who is making the payment

    @NotNull(message = "Course ID is required")
    private Long courseId;           // If tied to a course

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than zero")
    private Double amount;           // Amount (use Double for consistency with entity)

    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3, message = "Currency must be a 3-letter ISO code")
    private String currency;         // e.g. "INR", "USD"

    private String paymentMethodId;  // Stripe PaymentMethod ID from frontend
}
