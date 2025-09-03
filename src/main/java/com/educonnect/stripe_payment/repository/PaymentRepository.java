package com.educonnect.stripe_payment.repository;

import com.educonnect.stripe_payment.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // Find by Stripe PaymentIntent ID
    Optional<Payment> findByPaymentIntentId(String paymentIntentId);

    // Find all payments by a user
    Optional<Payment> findByUserId(Long userId);

    // Find all payments by course
    Optional<Payment> findByCourseId(Long courseId);
}
