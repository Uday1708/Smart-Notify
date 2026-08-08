package com.smartnotify.notification.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartnotify.notification.entity.Notification;
import com.smartnotify.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final NotificationRepository notificationRepository;
    private final NotificationFallbackService fallbackService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "notification-requests", groupId = "notification-group")
    @Transactional
    public void consume(String notificationId) {
        log.debug("Consumed notification request for ID: {}", notificationId);
        
        Notification notification = notificationRepository.findById(notificationId).orElse(null);
        if (notification == null) {
            log.error("Notification not found for ID: {}", notificationId);
            return;
        }

        notification.setStatus("PROCESSING");
        notificationRepository.save(notification);

        try {
            List<String> channels = objectMapper.readValue(notification.getPreferredChannels(), new TypeReference<List<String>>() {});
            fallbackService.processWithFallback(notification, channels);
        } catch (Exception e) {
            log.error("Failed to parse channels or process fallback for notification {}", notificationId, e);
            notification.setStatus("DEAD_LETTERED");
        }
        
        notificationRepository.save(notification);
    }
}
