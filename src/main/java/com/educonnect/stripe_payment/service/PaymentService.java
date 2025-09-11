package com.educonnect.stripe_payment.service;

import com.educonnect.stripe_payment.dto.PaymentRequestDTO;
import com.educonnect.stripe_payment.dto.PaymentResponseDTO;
import com.educonnect.stripe_payment.entity.Payment;
import com.educonnect.stripe_payment.repository.PaymentRepository;
import com.educonnect.stripe_payment.util.MoneyUtil;
import com.stripe.Stripe;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    @Transactional
    public PaymentResponseDTO createPaymentIntent(PaymentRequestDTO req, String token) throws Exception {
        // 1) Init Stripe
        Stripe.apiKey = stripeApiKey;

        // 2) Convert amount to minor units
        long amountMinor = MoneyUtil.toMinorUnits(req.getAmount(), req.getCurrency());

        // 3) Create PaymentIntent on Stripe
        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(amountMinor)
                .setCurrency(req.getCurrency().toLowerCase())
                .setAutomaticPaymentMethods(
                        PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                .setEnabled(true)      // allow Stripe to choose best method
                                .build()
                )
                .putAllMetadata(Map.of(
                        "userId", String.valueOf(req.getUserId()),
                        "courseId", String.valueOf(req.getCourseId()),
                        "token", token
                ))
                .build();

        PaymentIntent intent = PaymentIntent.create(params);

        // 4) Persist locally (status mirrors Stripe intent.getStatus())
        LocalDateTime now = LocalDateTime.now();
        Payment payment = Payment.builder()
                .userId(req.getUserId())
                .courseId(req.getCourseId())
                .paymentIntentId(intent.getId())
                .amount(req.getAmount())             // store major units (Double) as per your entity
                .currency(req.getCurrency().toUpperCase())
                .status(intent.getStatus())          // e.g., requires_payment_method, requires_confirmation, succeeded, etc.
                .createdAt(now)
                .updatedAt(now)
                .build();

        Payment saved = paymentRepository.save(payment);

        // 5) Return response with clientSecret (frontend will confirm)
        return PaymentResponseDTO.builder()
                .id(saved.getId())
                .paymentIntentId(intent.getId())
                .clientSecret(intent.getClientSecret())  // send to frontend for Stripe.js confirm
                .status(intent.getStatus())
                .amount(saved.getAmount())
                .currency(saved.getCurrency())
                .build();
    }

    @Transactional
    public void markStatus(String paymentIntentId, String newStatus) {
        paymentRepository.findByPaymentIntentId(paymentIntentId).ifPresent(p -> {
            p.setStatus(newStatus);
            p.setUpdatedAt(LocalDateTime.now());
            paymentRepository.save(p);
        });
    }

    public PaymentResponseDTO getPaymentStatus(String paymentIntentId) {
        return paymentRepository.findByPaymentIntentId(paymentIntentId)
                .map(p -> PaymentResponseDTO.builder()
                        .id(p.getId())
                        .paymentIntentId(p.getPaymentIntentId())
                        .status(p.getStatus())
                        .amount(p.getAmount())
                        .currency(p.getCurrency())
                        .build())
                .orElseThrow(() -> new RuntimeException("Payment with intent ID " + paymentIntentId + " not found."));
    }


}
