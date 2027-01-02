package com.ruleengine.service;

import com.ruleengine.engine.RuleEvaluator;
import com.ruleengine.engine.RuleNotFoundException;
import com.ruleengine.engine.PreFilterProcessor;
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
import java.util.UUID;

/** Coordinates rule storage and evaluation. */
@Service
public class RuleService {

    private final InMemoryRuleRepository repository;
    private final RuleEvaluator evaluator;
    private final PreFilterProcessor preFilterProcessor;
    private final RuleValidator validator;

    /** Creates a rule service with its repository, evaluator, filter processor, and validator. */
    public RuleService(
            InMemoryRuleRepository repository,
            RuleEvaluator evaluator,
            PreFilterProcessor preFilterProcessor,
            RuleValidator validator
    ) {
        this.repository = repository;
        this.evaluator = evaluator;
        this.preFilterProcessor = preFilterProcessor;
        this.validator = validator;
    }

    // @clause:ASHOK-2701:REQ-002 preprocesses the ad-hoc input before calling the evaluator.
    /** Evaluates the rule in an ad-hoc request against its optionally filtered data. */
    // @property-none: This collaborator orchestration is covered by the typed API request/response tests.
    public EvaluationResponse evaluateAdHoc(EvaluationRequest request) {
        return evaluator.evaluate(request.getRule(),
                preFilterProcessor.apply(request.getData(), request.getPreFilter()), request.isIncludeTrace());
    }

    // @clause:ASHOK-2701:REQ-002 preprocesses shared batch data before evaluating any rules.
    /** Evaluates all requested rules against the optionally filtered shared data. */
    // @property-none: This collaborator orchestration is covered by the typed API request/response tests.
    public BatchEvaluationResponse evaluateBatch(BatchEvaluationRequest request) {
        return evaluator.evaluateBatch(
                request.getRules(),
                preFilterProcessor.apply(request.getData(), request.getPreFilter()),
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

    // @clause:ASHOK-2701:REQ-003 leaves stored-rule evaluation unchanged when no filter is supplied.
    /** Evaluates a stored rule against optionally filtered request data. */
    // @property-none: This collaborator orchestration is covered by the typed API request/response tests.
    public EvaluationResponse evaluateStoredRule(String id, SavedRuleEvaluationRequest request) {
        RuleDefinition rule = getRule(id);
        return evaluator.evaluate(rule,
                preFilterProcessor.apply(request.getData(), request.getPreFilter()), request.isIncludeTrace());
    }

    /** Evaluates all stored rules against optionally filtered request data. */
    // @property-none: This collaborator orchestration is covered by the typed API request/response tests.
    public BatchEvaluationResponse evaluateAllStoredRules(SavedRuleEvaluationRequest request) {
        List<RuleDefinition> rules = repository.findAllSortedByPriority();
        return evaluator.evaluateBatch(
                rules,
                preFilterProcessor.apply(request.getData(), request.getPreFilter()),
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
