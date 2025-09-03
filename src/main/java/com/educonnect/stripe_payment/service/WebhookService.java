package com.educonnect.stripe_payment.service;

import com.educonnect.stripe_payment.entity.WebhookEvent;
import com.educonnect.stripe_payment.repository.WebhookEventRepository;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class WebhookService {

    private final WebhookEventRepository webhookEventRepository;
    private final PaymentService paymentService;

    @Value("${stripe.webhook.secret}")
    private String webhookSecret;

    /**
     * Verify signature, store event, and update Payment based on type.
     */
    @Transactional
    public void handle(String payload, String signatureHeader) throws SignatureVerificationException {
        // 1) Verify webhook signature
        Event event = Webhook.constructEvent(payload, signatureHeader, webhookSecret);

        // 2) Idempotency: skip if already processed
        String eventId = event.getId();
        if (webhookEventRepository.existsByEventId(eventId)) {
            return; // already handled
        }

        // 3) Persist raw event
        WebhookEvent saved = webhookEventRepository.save(
                WebhookEvent.builder()
                        .eventId(eventId)
                        .payload(payload)
                        .receivedAt(LocalDateTime.now())
                        .build()
        );

        System.out.println("Processing event: {}" + event.getType());

        // 4) Act on important events
        String type = event.getType();
        switch (type) {
            case "payment_intent.succeeded" -> {
                event.getDataObjectDeserializer().getObject().ifPresent(obj -> {
                    if (obj instanceof PaymentIntent pi) {
                        paymentService.markStatus(pi.getId(), "succeeded");
                    }
                });
                // TODO (optional): call user-service to enroll student in the course
            }
            case "payment_intent.payment_failed" -> {
                PaymentIntent pi = (PaymentIntent) event.getDataObjectDeserializer()
                        .getObject().orElseThrow();
                paymentService.markStatus(pi.getId(), "failed");
            }
            case "payment_intent.canceled" -> {
                PaymentIntent pi = (PaymentIntent) event.getDataObjectDeserializer()
                        .getObject().orElseThrow();
                paymentService.markStatus(pi.getId(), "canceled");
            }
            default -> {
                // ignore others or add cases as needed
            }
        }
    }
}
