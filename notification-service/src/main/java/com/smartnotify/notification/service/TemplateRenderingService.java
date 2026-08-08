package com.smartnotify.notification.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartnotify.notification.entity.NotificationTemplate;
import com.smartnotify.notification.exception.TemplateNotFoundException;
import com.smartnotify.notification.repository.NotificationTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class TemplateRenderingService {

    private final NotificationTemplateRepository templateRepository;
    private final ObjectMapper objectMapper;

    public RenderedTemplate render(String type, String channel, String templateDataJson) {
        NotificationTemplate template = templateRepository.findByNotificationTypeAndChannel(type, channel)
                .orElseThrow(() -> new TemplateNotFoundException("Template not found for type: " + type + ", channel: " + channel));

        Map<String, Object> data;
        try {
            data = objectMapper.readValue(templateDataJson, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            data = Map.of();
        }

        String renderedSubject = template.getSubject();
        if (renderedSubject != null) {
            renderedSubject = replacePlaceholders(renderedSubject, data);
        }

        String renderedBody = replacePlaceholders(template.getBodyTemplate(), data);

        return new RenderedTemplate(renderedSubject, renderedBody);
    }

    private String replacePlaceholders(String text, Map<String, Object> data) {
        String result = text;
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            result = result.replace("{{" + entry.getKey() + "}}", String.valueOf(entry.getValue()));
        }
        return result;
    }

    public record RenderedTemplate(String subject, String body) {}
}
