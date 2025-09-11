package com.educonnect.stripe_payment.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Reference to the user who made the payment
    @NotNull(message = "User ID is required")
    private Long userId;

    // Reference to course (or product) purchased
    @NotNull(message = "Course ID is required")
    private Long courseId;

    // Stripe’s paymentIntentId for reconciliation
    @NotBlank(message = "Payment Intent ID cannot be blank")
    @Column(nullable = false, unique = true)
    private String paymentIntentId;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than zero")
    private Double amount;

    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3, message = "Currency must be a 3-letter ISO code")
    private String currency;

    // success, failed, pending, refunded, etc.
    @NotBlank(message = "Status is required")
    private String status;

    @PastOrPresent(message = "CreatedAt cannot be in the future")
    private LocalDateTime createdAt;

    @PastOrPresent(message = "UpdatedAt cannot be in the future")
    private LocalDateTime updatedAt;
}
