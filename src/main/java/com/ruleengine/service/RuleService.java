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
import com.ruleengine.model.GroupEvaluationRequest;
import com.ruleengine.model.GroupEvaluationResponse;
import com.ruleengine.model.OperatorInfo;
import com.ruleengine.model.RuleDefinition;
import com.ruleengine.model.SavedRuleEvaluationRequest;
import com.ruleengine.model.ValidationResult;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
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
        return evaluator.evaluate(request.getRule(), request.getData(), request.isIncludeTrace());
    }

    // @clause:EVALUATION-GROUPS-5:REQ-001
    // Reuses rule evaluation independently for each row, so a match requires balance > 100 and active status.
    // @clause:EVALUATION-GROUPS-5:REQ-002
    // Collects each row's Boolean match without changing the input order or dropping results.
    public GroupEvaluationResponse evaluateGroup(GroupEvaluationRequest request) {
        ValidationResult validation = validator.validate(request.getRule());
        if (!validation.valid()) {
            throw new RuleValidationException(validation.errors());
        }

        List<Boolean> results = request.getRows().stream()
                .map(row -> evaluator.evaluate(request.getRule(), row, false).matched())
                .toList();
        return new GroupEvaluationResponse(results);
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
