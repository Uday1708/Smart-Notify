package com.smartnotify.notification.channel;

import com.smartnotify.notification.exception.NotificationDeliveryException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
@Slf4j
public class SmsNotificationAdapter implements NotificationChannelAdapter {

    private final Random random = new Random();

    @Override
    public boolean send(String to, String subject, String body, String channel) {
        simulateLatency(200, 500);
        
        if (random.nextInt(100) < 85) {
            log.info("SMS delivered to userId: {}", to);
            return true;
        } else {
            throw new NotificationDeliveryException("SMS provider unavailable");
        }
    }

    @Override
    public String getChannelName() {
        return "SMS";
    }

    private void simulateLatency(int min, int max) {
        try {
            Thread.sleep(random.nextInt(max - min) + min);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
