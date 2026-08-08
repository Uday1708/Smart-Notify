package com.smartnotify.notification.repository;

import com.smartnotify.notification.entity.NotificationTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate, String> {
    Optional<NotificationTemplate> findByNotificationTypeAndChannel(String notificationType, String channel);
}
