package com.smartnotify.notification.channel;

import com.smartnotify.notification.exception.NotificationDeliveryException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
@Slf4j
public class EmailNotificationAdapter implements NotificationChannelAdapter {

    private final Random random = new Random();

    @Override
    public boolean send(String to, String subject, String body, String channel) {
        simulateLatency(300, 700);
        
        if (random.nextInt(100) < 95) {
            log.info("EMAIL delivered to userId: {}", to);
            return true;
        } else {
            throw new NotificationDeliveryException("Email bounce or SMTP error");
        }
    }

    @Override
    public String getChannelName() {
        return "EMAIL";
    }

    private void simulateLatency(int min, int max) {
        try {
            Thread.sleep(random.nextInt(max - min) + min);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
