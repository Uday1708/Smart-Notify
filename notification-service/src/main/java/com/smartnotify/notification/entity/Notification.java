package com.smartnotify.notification.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false, length = 36)
    private String id;

    @Column(name = "user_id", length = 255)
    private String userId;

    @Column(length = 100)
    private String type;

    @Column(length = 50)
    private String status;

    @Column(name = "preferred_channels", length = 4000)
    private String preferredChannels;

    @Column(name = "successful_channel", length = 50)
    private String successfulChannel;

    @Column(name = "attempts")
    @Builder.Default
    private Integer attempts = 0;

    @Column(name = "template_data", length = 4000)
    private String templateData;

    @CreationTimestamp
    @Column(name = "created_at", columnDefinition = "TIMESTAMP")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", columnDefinition = "TIMESTAMP")
    private LocalDateTime updatedAt;

    @Column(name = "delivered_at", columnDefinition = "TIMESTAMP")
    private LocalDateTime deliveredAt;
}
