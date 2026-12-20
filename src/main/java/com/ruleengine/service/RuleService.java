package com.ruleengine.service;

import com.ruleengine.engine.RuleEvaluator;
import com.ruleengine.engine.RuleNotFoundException;
import com.ruleengine.engine.RuleValidationException;
import com.ruleengine.engine.RuleValidator;
import com.ruleengine.model.BatchEvaluationRequest;
import com.ruleengine.model.BatchEvaluationResponse;
import com.ruleengine.model.ComparisonOperator;
import com.ruleengine.model.EvaluationRequest;
import com.ruleengine.model.EvaluationResponse;
import com.ruleengine.model.OperatorInfo;
import com.ruleengine.model.RuleDefinition;
import com.ruleengine.model.SavedRuleEvaluationRequest;
import com.ruleengine.model.ValidationResult;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class RuleService {

    private final InMemoryRuleRepository repository;
    private final RuleEvaluator evaluator;
    private final RuleValidator validator;

    public RuleService(
            InMemoryRuleRepository repository,
            RuleEvaluator evaluator,
            RuleValidator validator
    ) {
        this.repository = repository;
        this.evaluator = evaluator;
        this.validator = validator;
    }

    public EvaluationResponse evaluateAdHoc(EvaluationRequest request) {
        if (request.isGrouped()) {
            if (!(request.getData() instanceof List<?> rawRows)) {
                throw new RuleValidationException(List.of("Grouped input data must be a JSON array"));
            }
            List<Map<String, Object>> rows = rawRows.stream()
                    .filter(Map.class::isInstance)
                    .map(value -> (Map<String, Object>) value)
                    .toList();
            if (rows.size() != rawRows.size()) {
                throw new RuleValidationException(List.of("Each grouped input row must be a JSON object"));
            }
            return evaluator.evaluateGrouped(request.getRule(), rows, request.getGroupingKeys());
        }
        if (!(request.getData() instanceof Map<?, ?> rawData)) {
            throw new RuleValidationException(List.of("Input data must be a JSON object"));
        }
        Map<String, Object> data = (Map<String, Object>) rawData;
        return evaluator.evaluate(request.getRule(), data, request.isIncludeTrace());
    }

    public BatchEvaluationResponse evaluateBatch(BatchEvaluationRequest request) {
        return evaluator.evaluateBatch(
                request.getRules(),
                request.getData(),
                request.isStopOnFirstMatch(),
                request.isIncludeTrace()
        );
    }

    public ValidationResult validateRule(RuleDefinition rule) {
        return validator.validate(rule);
    }

    public RuleDefinition createRule(RuleDefinition rule) {
        ensureValid(rule);
        if (rule.getId() == null || rule.getId().isBlank()) {
            rule.setId(UUID.randomUUID().toString());
        }
        return repository.save(rule);
    }

    public RuleDefinition updateRule(String id, RuleDefinition rule) {
        if (repository.findById(id).isEmpty()) {
            throw new RuleNotFoundException(id);
        }
        ensureValid(rule);
        rule.setId(id);
        return repository.save(rule);
    }

    public RuleDefinition getRule(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuleNotFoundException(id));
    }

    public List<RuleDefinition> listRules() {
        return repository.findAllSortedByPriority();
    }

    public void deleteRule(String id) {
        if (!repository.deleteById(id)) {
            throw new RuleNotFoundException(id);
        }
    }

    public EvaluationResponse evaluateStoredRule(String id, SavedRuleEvaluationRequest request) {
        RuleDefinition rule = getRule(id);
        return evaluator.evaluate(rule, request.getData(), request.isIncludeTrace());
    }

    public BatchEvaluationResponse evaluateAllStoredRules(SavedRuleEvaluationRequest request) {
        List<RuleDefinition> rules = repository.findAllSortedByPriority();
        return evaluator.evaluateBatch(
                rules,
                request.getData(),
                request.isStopOnFirstMatch(),
                request.isIncludeTrace()
        );
    }

    public List<OperatorInfo> listOperators() {
        return Arrays.stream(ComparisonOperator.values())
                .map(op -> new OperatorInfo(
                        op.name(),
                        op.getAliases(),
                        op.requiresValue(),
                        op.getDescription()
                ))
                .toList();
    }

    private void ensureValid(RuleDefinition rule) {
        ValidationResult validation = validator.validate(rule);
        if (!validation.valid()) {
            throw new RuleValidationException(validation.errors());
        }
    }
}
