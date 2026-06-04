package com.kubadev.mail_sender.service;

import com.kubadev.mail_sender.exception.RateLimitExceededException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimitService {
    private static final int MAX_REQUESTS = 3;
    private static final int WINDOW_MINUTES = 10;

    private final Map<String, List<LocalDateTime>> requestStore = new ConcurrentHashMap<>();

    public void checkRateLimit(String clientIp, String siteId) {
        String key = buildKey(clientIp, siteId);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime windowStart = now.minusMinutes(WINDOW_MINUTES);

        List<LocalDateTime> requestTimes = requestStore.computeIfAbsent(key, ignored -> new ArrayList<>());

        synchronized (requestTimes) {
            requestTimes.removeIf(timestamp -> timestamp.isBefore(windowStart));

            if (requestTimes.size() >= MAX_REQUESTS) {
                throw new RateLimitExceededException("Too many requests. Please try again later.");
            }

            requestTimes.add(now);
        }
    }

    private String buildKey(String clientIp, String siteId) {
        return clientIp + ":" + siteId;
    }
}

