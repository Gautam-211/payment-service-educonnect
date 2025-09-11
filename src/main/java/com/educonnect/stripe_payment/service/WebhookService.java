package com.educonnect.stripe_payment.service;

import com.educonnect.stripe_payment.client.UserClient;
import com.educonnect.stripe_payment.entity.WebhookEvent;
import com.educonnect.stripe_payment.repository.WebhookEventRepository;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.PaymentIntent;
import com.stripe.net.ApiResource;
import com.stripe.net.Webhook;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebhookService {

    private final WebhookEventRepository webhookEventRepository;
    private final PaymentService paymentService;
    private final UserClient userClient;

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

        // 4) Act on important events
        String type = event.getType();
        switch (type) {
            case "payment_intent.succeeded" -> {
                log.info("Processing succeeded event for id: {}", eventId);

                try {
                    JsonObject json = JsonParser.parseString(event.getData().getObject().toJson()).getAsJsonObject();

                    // Extract PaymentIntent id safely
                    String paymentIntentId = json.has("id") ? json.get("id").getAsString() : "unknown";

                    // Extract metadata
                    JsonObject metadataJson = json.getAsJsonObject("metadata");

                    String userIdStr = metadataJson.has("userId") ? metadataJson.get("userId").getAsString() : null;
                    String token = metadataJson.has("token") ? metadataJson.get("token").getAsString() : null;
                    String courseIdStr = metadataJson.has("courseId") ? metadataJson.get("courseId").getAsString() : null;

                    if (token != null && courseIdStr != null && userIdStr != null) {
                        Long courseId = Long.valueOf(courseIdStr);
                        Long userId = Long.valueOf(userIdStr);

                        try {
                            userClient.enrollInCourse(courseId, token);
                            log.info("Enrolled user {} into course {} after successful payment {}", userId, courseId, paymentIntentId);
                        } catch (Exception e) {
                            log.error("Failed to enroll user {} into course {} after payment {}", userId, courseId, paymentIntentId, e);
                        }
                    } else {
                        log.warn("Payment {} succeeded but metadata is missing userId/courseId/token", paymentIntentId);
                    }

                } catch (Exception ex) {
                    String rawJson = event.getData().getObject().toJson();
                    log.error("Failed to deserialize PaymentIntent. Raw JSON: {} | Error: {}", rawJson, ex.getMessage(), ex);
                }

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
