package com.turbopos.rewards.model;

public record ProcessedResult(
        String transactionId,
        String customerId,
        long pointsEarned,
        long totalPoints,
        String status,
        String message,
        long processedAtEpochMs) {}
