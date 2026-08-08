package com.smartnotify.notification.service;

import com.smartnotify.notification.channel.NotificationChannelAdapter;
import com.smartnotify.notification.entity.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationFallbackService {

    private final List<NotificationChannelAdapter> adapters;
    private final TemplateRenderingService renderingService;
    private final NotificationDeliveryService deliveryService;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void processWithFallback(Notification notification, List<String> channels) {
        for (String channel : channels) {
            NotificationChannelAdapter adapter = getAdapter(channel);
            if (adapter == null) {
                log.warn("Adapter not found for channel: {}", channel);
                continue;
            }

            try {
                TemplateRenderingService.RenderedTemplate rendered = renderingService.render(
                        notification.getType(), channel, notification.getTemplateData());
                
                boolean success = deliveryService.tryDeliverWithRetry(adapter, notification, rendered);
                if (success) {
                    notification.setStatus("SENT");
                    notification.setSuccessfulChannel(channel);
                    notification.setDeliveredAt(java.time.LocalDateTime.now());
                    return; // Stop chain on success
                }
            } catch (Exception e) {
                log.error("Channel {} failed permanently for notification {}", channel, notification.getId(), e);
            }
        }
        
        notification.setStatus("DEAD_LETTERED");
        kafkaTemplate.send("notification-dlq", notification);
    }

    private NotificationChannelAdapter getAdapter(String channel) {
        return adapters.stream()
                .filter(a -> a.getChannelName().equalsIgnoreCase(channel))
                .findFirst()
                .orElse(null);
    }
}
