package com.smartnotify.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatsResponse {
    private long totalSent;
    private String successRate;
    private Map<String, ChannelStats> byChannel;
    private long deadLettered;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ChannelStats {
        private long sent;
        private long failed;
    }
}
