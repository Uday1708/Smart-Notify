package com.smartnotify.notification.service;

import com.smartnotify.notification.entity.NotificationTemplate;
import com.smartnotify.notification.repository.NotificationTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final NotificationTemplateRepository repository;

    @Override
    public void run(String... args) {
        log.info("Checking and initializing templates...");

        List<NotificationTemplate> templates = List.of(
            NotificationTemplate.builder().notificationType("ORDER_SHIPPED").channel("EMAIL")
                .subject("Your order {{orderId}} has shipped!")
                .bodyTemplate("Hi {{name}}, great news! Your order #{{orderId}} is on its way and will arrive by {{deliveryDate}}. Track it here: {{trackingUrl}}").build(),
            NotificationTemplate.builder().notificationType("ORDER_SHIPPED").channel("SMS")
                .bodyTemplate("Hi {{name}}, order #{{orderId}} shipped! Arrives {{deliveryDate}}. Track: {{trackingUrl}}").build(),
            NotificationTemplate.builder().notificationType("ORDER_SHIPPED").channel("PUSH")
                .bodyTemplate("Order #{{orderId}} is on its way! Tap to track.").build(),
            
            NotificationTemplate.builder().notificationType("WELCOME").channel("EMAIL")
                .subject("Welcome to SmartNotify, {{name}}!")
                .bodyTemplate("Hi {{name}}, welcome aboard! Your account is ready. Get started at {{loginUrl}}").build(),
            NotificationTemplate.builder().notificationType("WELCOME").channel("SMS")
                .bodyTemplate("Welcome {{name}}! Your SmartNotify account is active.").build(),
            NotificationTemplate.builder().notificationType("WELCOME").channel("PUSH")
                .bodyTemplate("Welcome {{name}}! Tap to explore your dashboard.").build(),

            NotificationTemplate.builder().notificationType("PASSWORD_RESET").channel("EMAIL")
                .subject("Reset your password")
                .bodyTemplate("Hi {{name}}, click here to reset your password: {{resetUrl}}. This link expires in 15 minutes.").build(),
            NotificationTemplate.builder().notificationType("PASSWORD_RESET").channel("SMS")
                .bodyTemplate("Your SmartNotify reset code: {{resetCode}}. Expires in 15 min.").build()
        );

        for (NotificationTemplate t : templates) {
            if (repository.findByNotificationTypeAndChannel(t.getNotificationType(), t.getChannel()).isEmpty()) {
                repository.save(t);
                log.info("Initialized template {}/{}", t.getNotificationType(), t.getChannel());
            }
        }
        
        log.info("Initialization complete.");
    }
}
