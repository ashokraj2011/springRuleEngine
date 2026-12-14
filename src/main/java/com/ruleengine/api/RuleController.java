package com.ruleengine.api;

import com.ruleengine.model.*;
import com.ruleengine.service.RuleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class RuleController {

    private final RuleService service;

    public RuleController(RuleService service) {
        this.service = service;
    }

    // ---- Ad-hoc evaluation: send rule JSON + data in one request ----
    @PostMapping("/evaluate")
    public EvaluationResponse evaluate(@Valid @RequestBody EvaluationRequest request) {
        return service.evaluateAdHoc(request);
    }

    // @clause:ASHOK-101:REQ-001 The predicate namespace selects the relation rows evaluated by this endpoint.
    // @clause:ASHOK-101:REQ-002 The response preserves one match result per selected row in input order.
    // @clause:ASHOK-101:AC-001 The account predicate matches only rows with balance above 100 and active status.
    // @clause:ASHOK-101:AC-002 This route evaluates namespace-specific attributes using the supported predicate grammar.
    @PostMapping("/evaluate/groups")
    public GroupedEvaluationResponse evaluateGroups(@Valid @RequestBody GroupedEvaluationRequest request) {
        return service.evaluateGrouped(request);
    }

    @PostMapping("/evaluate/batch")
    public BatchEvaluationResponse evaluateBatch(@Valid @RequestBody BatchEvaluationRequest request) {
        return service.evaluateBatch(request);
    }

    @PostMapping("/rules/validate")
    public ValidationResult validate(@RequestBody RuleDefinition rule) {
        return service.validateRule(rule);
    }

    // ---- Stored rules ----
    @PostMapping("/rules")
    @ResponseStatus(HttpStatus.CREATED)
    public RuleDefinition create(@Valid @RequestBody RuleDefinition rule) {
        return service.createRule(rule);
    }

    @GetMapping("/rules")
    public List<RuleDefinition> list() {
        return service.listRules();
    }

    @GetMapping("/rules/{id}")
    public RuleDefinition get(@PathVariable String id) {
        return service.getRule(id);
    }

    @PutMapping("/rules/{id}")
    public RuleDefinition update(@PathVariable String id, @Valid @RequestBody RuleDefinition rule) {
        return service.updateRule(id, rule);
    }

    @DeleteMapping("/rules/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        service.deleteRule(id);
    }

    @PostMapping("/rules/{id}/evaluate")
    public EvaluationResponse evaluateStored(@PathVariable String id,
                                             @Valid @RequestBody SavedRuleEvaluationRequest request) {
        return service.evaluateStoredRule(id, request);
    }

    @PostMapping("/rules/evaluate")
    public BatchEvaluationResponse evaluateAllStored(@Valid @RequestBody SavedRuleEvaluationRequest request) {
        return service.evaluateAllStoredRules(request);
    }

    @GetMapping("/operators")
    public List<OperatorInfo> operators() {
        return service.listOperators();
    }
}
