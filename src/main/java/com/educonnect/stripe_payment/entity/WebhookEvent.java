package com.educonnect.stripe_payment.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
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

    @NotBlank(message = "Event ID is required")
    @Column(unique = true, nullable = false)
    private String eventId; // Stripe event id (e.g. evt_1234)

    @NotBlank(message = "Payload cannot be empty")
    @Lob
    private String payload; // Raw JSON payload for debugging

    @NotNull(message = "ReceivedAt timestamp is required")
    @PastOrPresent(message = "ReceivedAt cannot be in the future")
    private LocalDateTime receivedAt;
}
