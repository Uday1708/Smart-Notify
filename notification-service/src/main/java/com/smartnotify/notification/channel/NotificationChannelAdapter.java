package com.smartnotify.notification.channel;

public interface NotificationChannelAdapter {
    boolean send(String to, String subject, String body, String channel);
    String getChannelName();
}
