package com.smartnotify.notification.exception;

import lombok.Getter;

@Getter
public class RateLimitExceededException extends RuntimeException {
    private final String userId;
    private final int limit;
    private final int windowSeconds;

    public RateLimitExceededException(String message, String userId, int limit, int windowSeconds) {
        super(message);
        this.userId = userId;
        this.limit = limit;
        this.windowSeconds = windowSeconds;
    }
}
