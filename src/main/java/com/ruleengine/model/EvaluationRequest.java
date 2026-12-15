package com.ruleengine.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public class EvaluationRequest {

    // @clause:DEC-16:AC-001
    @NotNull(message = "Rule definition must not be null")
    @Valid
    private RuleDefinition rule;

    @NotNull(message = "Input data must not be null")
    private Map<String, Object> data;

    private boolean includeTrace = true;

    public EvaluationRequest() {
    }

    public EvaluationRequest(RuleDefinition rule, Map<String, Object> data, boolean includeTrace) {
        this.rule = rule;
        this.data = data;
        this.includeTrace = includeTrace;
    }

    public RuleDefinition getRule() {
        return rule;
    }

    public void setRule(RuleDefinition rule) {
        this.rule = rule;
    }

    public Map<String, Object> getData() {
        return data;
    }

    public void setData(Map<String, Object> data) {
        this.data = data;
    }

    public boolean isIncludeTrace() {
        return includeTrace;
    }

    public void setIncludeTrace(boolean includeTrace) {
        this.includeTrace = includeTrace;
    }
}
