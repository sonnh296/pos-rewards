package com.turbopos.rewards.service;

import com.turbopos.rewards.model.RewardRule;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class RewardEngine {

    public long calculatePoints(double amount, List<RewardRule> rules) {
        RewardRule selected = rules.stream()
                .filter(rule -> rule.isApplicable(amount))
                .findFirst()
                .orElseGet(() -> new RewardRule(1.0, 0, Long.MAX_VALUE));
        return (long) Math.floor(amount * selected.multiplier() / 1_000d);
    }
}
