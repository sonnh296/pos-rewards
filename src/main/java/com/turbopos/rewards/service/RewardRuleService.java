package com.turbopos.rewards.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.turbopos.rewards.model.RewardRule;
import java.time.Duration;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class RewardRuleService {

    private static final String DEFAULT_STORE = "DEFAULT";
    private final Cache<String, List<RewardRule>> ruleCache;

    public RewardRuleService() {
        this.ruleCache = Caffeine.newBuilder()
                .initialCapacity(32)
                .maximumSize(1_000)
                .expireAfterWrite(Duration.ofMinutes(30))
                .build();
    }

    public List<RewardRule> getRules(String storeCode) {
        return ruleCache.get(normalizeStore(storeCode), this::loadRulesForStore);
    }

    private List<RewardRule> loadRulesForStore(String storeCode) {
        if ("VIP_STORE".equalsIgnoreCase(storeCode)) {
            return List.of(
                    new RewardRule(1.5, 0, 500_000),
                    new RewardRule(2.0, 500_000, Long.MAX_VALUE));
        }
        return List.of(
                new RewardRule(1.0, 0, 500_000),
                new RewardRule(1.2, 500_000, Long.MAX_VALUE));
    }

    private String normalizeStore(String storeCode) {
        if (storeCode == null || storeCode.isBlank()) {
            return DEFAULT_STORE;
        }
        return storeCode.trim().toUpperCase();
    }
}
