package com.educonnect.stripe_payment.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "webhook_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebhookEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String eventId; // Stripe event id (e.g. evt_1234)

    @Lob
    private String payload; // Raw JSON payload for debugging

    private LocalDateTime receivedAt;
}
