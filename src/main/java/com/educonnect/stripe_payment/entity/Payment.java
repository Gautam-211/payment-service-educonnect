package com.educonnect.stripe_payment.entity;

import jakarta.persistence.*;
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
    private Long userId;

    // Reference to course (or product) purchased
    private Long courseId;

    // Stripe’s paymentIntentId for reconciliation
    @Column(nullable = false, unique = true)
    private String paymentIntentId;

    private Double amount;

    private String currency;

    // success, failed, pending, refunded, etc.
    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
