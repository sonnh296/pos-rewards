package com.turbopos.rewards.service;

import com.turbopos.rewards.exception.RewardProcessingException;
import com.turbopos.rewards.model.ProcessedResult;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RewardProcessingService {

    private final RedissonClient redissonClient;
    private final StringRedisTemplate redisTemplate;
    private final RewardRuleService rewardRuleService;
    private final RewardEngine rewardEngine;
    private final AsyncTransactionLogger asyncTransactionLogger;

    public RewardProcessingService(
            RedissonClient redissonClient,
            StringRedisTemplate redisTemplate,
            RewardRuleService rewardRuleService,
            RewardEngine rewardEngine,
            AsyncTransactionLogger asyncTransactionLogger) {
        this.redissonClient = redissonClient;
        this.redisTemplate = redisTemplate;
        this.rewardRuleService = rewardRuleService;
        this.rewardEngine = rewardEngine;
        this.asyncTransactionLogger = asyncTransactionLogger;
    }

    public ProcessedResult process(String transactionId, String customerId, String storeCode, double amount) {
        validateInput(transactionId, customerId, amount);

        String lockKey = "lock:customer:" + customerId;
        RLock lock = redissonClient.getLock(lockKey);
        boolean acquired = false;

        try {
            acquired = lock.tryLock(200, 3_000, TimeUnit.MILLISECONDS);
            if (!acquired) {
                throw new RewardProcessingException("Could not acquire lock for customer " + customerId);
            }

            String txnKey = "txn:processed:" + transactionId;
            Boolean firstSeen = redisTemplate.opsForValue().setIfAbsent(txnKey, "1", java.time.Duration.ofMinutes(10));
            if (Boolean.FALSE.equals(firstSeen)) {
                long totalPoints = readCurrentTotalPoints(customerId);
                return new ProcessedResult(
                        transactionId,
                        customerId,
                        0,
                        totalPoints,
                        "DUPLICATE",
                        "Transaction already processed",
                        Instant.now().toEpochMilli());
            }

            List<com.turbopos.rewards.model.RewardRule> rules = rewardRuleService.getRules(storeCode);
            long pointsEarned = rewardEngine.calculatePoints(amount, rules);
            Long total = redisTemplate.opsForValue().increment("points:customer:" + customerId, pointsEarned);
            long totalPoints = total == null ? pointsEarned : total;

            ProcessedResult result = new ProcessedResult(
                    transactionId,
                    customerId,
                    pointsEarned,
                    totalPoints,
                    "OK",
                    "Processed successfully",
                    Instant.now().toEpochMilli());

            asyncTransactionLogger.logTransaction(result, storeCode, amount);
            return result;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RewardProcessingException("Interrupted while processing transaction", e);
        } finally {
            if (acquired && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private long readCurrentTotalPoints(String customerId) {
        String value = redisTemplate.opsForValue().get("points:customer:" + customerId);
        if (value == null || value.isBlank()) {
            return 0L;
        }
        return Long.parseLong(value);
    }

    private void validateInput(String transactionId, String customerId, double amount) {
        if (transactionId == null || transactionId.isBlank()) {
            throw new RewardProcessingException("transaction_id is required");
        }
        if (customerId == null || customerId.isBlank()) {
            throw new RewardProcessingException("customer_id is required");
        }
        if (amount <= 0) {
            throw new RewardProcessingException("amount must be > 0");
        }
    }
}
