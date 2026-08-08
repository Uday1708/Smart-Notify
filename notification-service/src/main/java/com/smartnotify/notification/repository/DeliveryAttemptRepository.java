package com.smartnotify.notification.repository;

import com.smartnotify.notification.entity.DeliveryAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeliveryAttemptRepository extends JpaRepository<DeliveryAttempt, String> {
    List<DeliveryAttempt> findByNotificationIdOrderByAttemptedAtAsc(String notificationId);
}
