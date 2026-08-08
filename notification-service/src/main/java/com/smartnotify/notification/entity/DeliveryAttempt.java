package com.smartnotify.notification.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "delivery_attempts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false, length = 36)
    private String id;

    @Column(name = "notification_id", length = 36)
    private String notificationId;

    @Column(length = 50)
    private String channel;

    @Column(name = "attempt_number")
    private Integer attemptNumber;

    @Column(length = 50)
    private String status;

    @Column(name = "error_message", length = 4000)
    private String errorMessage;

    @CreationTimestamp
    @Column(name = "attempted_at", columnDefinition = "TIMESTAMP")
    private LocalDateTime attemptedAt;
}
