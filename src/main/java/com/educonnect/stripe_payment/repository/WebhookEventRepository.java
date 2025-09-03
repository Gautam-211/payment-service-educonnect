package com.educonnect.stripe_payment.repository;

import com.educonnect.stripe_payment.entity.WebhookEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WebhookEventRepository extends JpaRepository<WebhookEvent, Long> {

    // Find webhook event by Stripe's eventId
    Optional<WebhookEvent> findByEventId(String eventId);

    // Check if an eventId already exists (helps avoid duplicate processing)
    boolean existsByEventId(String eventId);
}
