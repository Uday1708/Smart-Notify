package com.smartnotify.notification.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartnotify.notification.dto.NotificationRequest;
import com.smartnotify.notification.dto.NotificationResponse;
import com.smartnotify.notification.dto.StatsResponse;
import com.smartnotify.notification.entity.DeliveryAttempt;
import com.smartnotify.notification.entity.Notification;
import com.smartnotify.notification.exception.NotificationNotFoundException;
import com.smartnotify.notification.exception.RateLimitExceededException;
import com.smartnotify.notification.repository.DeliveryAttemptRepository;
import com.smartnotify.notification.repository.NotificationRepository;
import com.smartnotify.notification.service.RedisRateLimiter;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {

    private final NotificationRepository notificationRepository;
    private final DeliveryAttemptRepository attemptRepository;
    private final RedisRateLimiter rateLimiter;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @PostMapping("/send")
    @Operation(summary = "Send a notification", description = "Queues a notification for delivery.")
    public ResponseEntity<NotificationResponse> sendNotification(@Valid @RequestBody NotificationRequest request) throws JsonProcessingException {
        
        if (!rateLimiter.isAllowed(request.getUserId())) {
            throw new RateLimitExceededException("Rate limit exceeded for user", request.getUserId(), 10, 3600);
        }

        Notification notification = Notification.builder()
                .userId(request.getUserId())
                .type(request.getType())
                .status("PENDING")
                .preferredChannels(objectMapper.writeValueAsString(request.getChannels()))
                .templateData(objectMapper.writeValueAsString(request.getTemplateData()))
                .build();

        notification = notificationRepository.save(notification);
        
        kafkaTemplate.send("notification-requests", notification.getId());

        NotificationResponse response = new NotificationResponse(
                notification.getId(),
                "PENDING",
                "Notification queued for delivery"
        );
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    @GetMapping("/{id}/status")
    @Operation(summary = "Get notification status", description = "Retrieves full details of a notification including delivery attempts.")
    public ResponseEntity<Map<String, Object>> getStatus(@PathVariable String id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new NotificationNotFoundException("Notification not found with ID: " + id));

        List<DeliveryAttempt> attempts = attemptRepository.findByNotificationIdOrderByAttemptedAtAsc(id);

        Map<String, Object> response = new HashMap<>();
        response.put("id", notification.getId());
        response.put("userId", notification.getUserId());
        response.put("type", notification.getType());
        response.put("status", notification.getStatus());
        response.put("successfulChannel", notification.getSuccessfulChannel());
        response.put("attempts", notification.getAttempts());
        response.put("createdAt", notification.getCreatedAt());
        response.put("deliveredAt", notification.getDeliveredAt());
        response.put("deliveryAttempts", attempts);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get user notifications", description = "Retrieves the last 20 notifications for a user.")
    public ResponseEntity<List<Notification>> getUserNotifications(@PathVariable String userId) {
        return ResponseEntity.ok(notificationRepository.findTop20ByUserIdOrderByCreatedAtDesc(userId));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get delivery stats", description = "Retrieves delivery stats for the last 24 hours.")
    public ResponseEntity<StatsResponse> getStats() {
        LocalDateTime last24h = LocalDateTime.now().minusDays(1);
        
        List<Notification> recent = notificationRepository.findAll().stream()
                .filter(n -> n.getCreatedAt() != null && n.getCreatedAt().isAfter(last24h))
                .collect(Collectors.toList());

        long totalSent = recent.stream().filter(n -> "SENT".equals(n.getStatus())).count();
        long total = recent.size();
        String successRate = total == 0 ? "0%" : String.format("%.1f%%", (totalSent * 100.0) / total);
        long deadLettered = recent.stream().filter(n -> "DEAD_LETTERED".equals(n.getStatus())).count();

        Map<String, StatsResponse.ChannelStats> byChannel = new HashMap<>();
        for (String channel : List.of("EMAIL", "SMS", "PUSH")) {
            long cSent = recent.stream().filter(n -> channel.equals(n.getSuccessfulChannel())).count();
            List<DeliveryAttempt> attempts = attemptRepository.findAll();
            long cFailed = attempts.stream()
                    .filter(a -> channel.equals(a.getChannel()) && "FAILED".equals(a.getStatus()) && a.getAttemptedAt().isAfter(last24h))
                    .count();
            
            byChannel.put(channel, new StatsResponse.ChannelStats(cSent, cFailed));
        }

        StatsResponse response = new StatsResponse(totalSent, successRate, byChannel, deadLettered);
        return ResponseEntity.ok(response);
    }
}
