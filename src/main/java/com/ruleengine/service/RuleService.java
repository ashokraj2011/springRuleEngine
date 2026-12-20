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
import com.ruleengine.model.EvaluationGroupRequest;
import com.ruleengine.model.EvaluationGroupResponse;
import com.ruleengine.model.EvaluationGroupResult;
import com.ruleengine.model.EvaluationGroupRow;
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

    // @clause:DEC-20-1:REQ-001 Evaluate each row's attributes independently and keep result order aligned to input rows.
    // @clause:DEC-20-1:REQ-002 Carry each row's namespace-specific identity metadata through to its result.
    public EvaluationGroupResponse evaluateGroup(EvaluationGroupRequest request) {
        List<EvaluationGroupResult> results = request.getRows().stream()
                .map(row -> evaluateGroupRow(request.getRule(), row))
                .toList();
        return new EvaluationGroupResponse(request.getNamespace(), results);
    }

    private EvaluationGroupResult evaluateGroupRow(RuleDefinition rule, EvaluationGroupRow row) {
        EvaluationResponse evaluation = evaluator.evaluate(
                rule,
                row.getAttributes(),
                false
        );
        return new EvaluationGroupResult(row.getMetadata(), evaluation.matched());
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
