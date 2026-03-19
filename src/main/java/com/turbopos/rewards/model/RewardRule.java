package com.turbopos.rewards.model;

public record RewardRule(double multiplier, long minAmount, long maxAmount) {

    public boolean isApplicable(double amount) {
        return amount >= minAmount && amount < maxAmount;
    }
}
