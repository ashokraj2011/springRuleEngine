package com.ruleengine.service;

import com.ruleengine.model.RuleDefinition;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class InMemoryRuleRepository {

    private final ConcurrentMap<String, RuleDefinition> store = new ConcurrentHashMap<>();

    public RuleDefinition save(RuleDefinition rule) {
        store.put(rule.getId(), rule);
        return rule;
    }

    public Optional<RuleDefinition> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<RuleDefinition> findAllSortedByPriority() {
        return store.values().stream()
                .sorted(Comparator.comparingInt(RuleDefinition::getPriority).reversed()
                        .thenComparing(RuleDefinition::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public boolean deleteById(String id) {
        return store.remove(id) != null;
    }

    public void clear() {
        store.clear();
    }
}
