package com.smartnotify.notification.service;

import com.smartnotify.notification.channel.NotificationChannelAdapter;
import com.smartnotify.notification.entity.DeliveryAttempt;
import com.smartnotify.notification.entity.Notification;
import com.smartnotify.notification.exception.NotificationDeliveryException;
import com.smartnotify.notification.repository.DeliveryAttemptRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationDeliveryService {

    private final DeliveryAttemptRepository attemptRepository;

    @Retryable(
            retryFor = {NotificationDeliveryException.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    @Transactional
    public boolean tryDeliverWithRetry(NotificationChannelAdapter adapter, Notification notification, TemplateRenderingService.RenderedTemplate rendered) {
        int attemptNum = notification.getAttempts() + 1;
        notification.setAttempts(attemptNum);

        DeliveryAttempt attempt = DeliveryAttempt.builder()
                .notificationId(notification.getId())
                .channel(adapter.getChannelName())
                .attemptNumber(attemptNum)
                .build();

        try {
            boolean success = adapter.send(notification.getUserId(), rendered.subject(), rendered.body(), adapter.getChannelName());
            attempt.setStatus(success ? "SUCCESS" : "FAILED");
            attemptRepository.save(attempt);
            return success;
        } catch (Exception e) {
            attempt.setStatus("FAILED");
            attempt.setErrorMessage(e.getMessage());
            attemptRepository.save(attempt);
            throw e;
        }
    }

    @Recover
    public boolean recover(NotificationDeliveryException e, NotificationChannelAdapter adapter, Notification notification, TemplateRenderingService.RenderedTemplate rendered) {
        log.warn("Recover reached after max retries for channel {} on notification {}", adapter.getChannelName(), notification.getId());
        return false;
    }
}
