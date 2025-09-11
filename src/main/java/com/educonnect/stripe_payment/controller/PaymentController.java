package com.educonnect.stripe_payment.controller;

import com.educonnect.stripe_payment.dto.PaymentRequestDTO;
import com.educonnect.stripe_payment.dto.PaymentResponseDTO;
import com.educonnect.stripe_payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/intents")
    public ResponseEntity<PaymentResponseDTO> createPaymentIntent(@Valid @RequestBody PaymentRequestDTO request,
    @RequestHeader("Authorization") String authHeader) throws Exception {

        String token = authHeader.substring(7);
        return ResponseEntity.ok(paymentService.createPaymentIntent(request, token));
    }

    @GetMapping("/{paymentIntentId}")
    public ResponseEntity<PaymentResponseDTO> getPaymentStatus(@PathVariable String paymentIntentId) throws Exception {
        return ResponseEntity.ok(paymentService.getPaymentStatus(paymentIntentId));
    }
}
