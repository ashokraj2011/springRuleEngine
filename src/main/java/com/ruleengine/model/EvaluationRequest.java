package com.ruleengine.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

/** Request containing one rule and its input data for ad-hoc evaluation. */
public class EvaluationRequest {

    @NotNull(message = "Rule definition must not be null")
    @Valid
    private RuleDefinition rule;

    @NotNull(message = "Input data must not be null")
    private Map<String, Object> data;

    // @clause:ASHOK-2701:REQ-001 accepts optional ordering criteria on the existing evaluation request.
    // @clause:ASHOK-2701:REQ-003 keeps the filter optional for backward-compatible evaluation.
    @Valid
    private PreFilter preFilter;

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

    /** Returns the optional pre-filter configuration. */
    public PreFilter getPreFilter() {
        return preFilter;
    }

    /** Sets the optional pre-filter configuration. */
    public void setPreFilter(PreFilter preFilter) {
        this.preFilter = preFilter;
    }

    public boolean isIncludeTrace() {
        return includeTrace;
    }

    public void setIncludeTrace(boolean includeTrace) {
        this.includeTrace = includeTrace;
    }
}
