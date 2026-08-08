package com.smartnotify.notification.channel;

import com.smartnotify.notification.exception.NotificationDeliveryException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
@Slf4j
public class PushNotificationAdapter implements NotificationChannelAdapter {

    private final Random random = new Random();

    @Override
    public boolean send(String to, String subject, String body, String channel) {
        simulateLatency(100, 300);
        
        if (random.nextInt(100) < 70) {
            log.info("PUSH delivered to userId: {}", to);
            return true;
        } else {
            throw new NotificationDeliveryException("Push token invalid or expired");
        }
    }

    @Override
    public String getChannelName() {
        return "PUSH";
    }

    private void simulateLatency(int min, int max) {
        try {
            Thread.sleep(random.nextInt(max - min) + min);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
