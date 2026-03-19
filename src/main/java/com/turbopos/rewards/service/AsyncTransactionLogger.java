package com.turbopos.rewards.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.turbopos.rewards.model.ProcessedResult;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class AsyncTransactionLogger {

    private static final Logger log = LoggerFactory.getLogger(AsyncTransactionLogger.class);
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public AsyncTransactionLogger(StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @Async("virtualThreadExecutor")
    public void logTransaction(ProcessedResult result, String storeCode, double amount) {
        String logKey = "txn:log:" + LocalDate.now(ZoneOffset.UTC);
        Map<String, Object> payload = new HashMap<>();
        payload.put("transactionId", result.transactionId());
        payload.put("customerId", result.customerId());
        payload.put("storeCode", storeCode);
        payload.put("amount", amount);
        payload.put("pointsEarned", result.pointsEarned());
        payload.put("totalPoints", result.totalPoints());
        payload.put("status", result.status());
        payload.put("processedAt", Instant.ofEpochMilli(result.processedAtEpochMs()).toString());
        try {
            redisTemplate.opsForHash().put(logKey, result.transactionId(), objectMapper.writeValueAsString(payload));
        } catch (JsonProcessingException e) {
            log.warn("Cannot serialize txn log for {}", result.transactionId(), e);
        }
    }
}
