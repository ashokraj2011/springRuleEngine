package com.ruleengine.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

// @clause:DEC-17-2:REQ-003
// The existing batch request remains the row-and-rules boundary with primary-key data.
public class BatchEvaluationRequest {

    @NotEmpty(message = "Rules list must not be empty")
    @Valid
    private List<RuleDefinition> rules;

    @NotNull(message = "Input data must not be null")
    private Map<String, Object> data;

    private boolean stopOnFirstMatch = false;

    private boolean includeTrace = true;

    public BatchEvaluationRequest() {
    }

    public List<RuleDefinition> getRules() {
        return rules;
    }

    public void setRules(List<RuleDefinition> rules) {
        this.rules = rules;
    }

    public Map<String, Object> getData() {
        return data;
    }

    public void setData(Map<String, Object> data) {
        this.data = data;
    }

    public boolean isStopOnFirstMatch() {
        return stopOnFirstMatch;
    }

    public void setStopOnFirstMatch(boolean stopOnFirstMatch) {
        this.stopOnFirstMatch = stopOnFirstMatch;
    }

    public boolean isIncludeTrace() {
        return includeTrace;
    }

    public void setIncludeTrace(boolean includeTrace) {
        this.includeTrace = includeTrace;
    }
}
