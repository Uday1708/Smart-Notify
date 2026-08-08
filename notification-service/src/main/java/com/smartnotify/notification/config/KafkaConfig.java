package com.smartnotify.notification.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic notificationRequestsTopic() {
        return TopicBuilder.name("notification-requests")
                .partitions(6)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic notificationDlqTopic() {
        return TopicBuilder.name("notification-dlq")
                .partitions(3)
                .replicas(1)
                .build();
    }
}
