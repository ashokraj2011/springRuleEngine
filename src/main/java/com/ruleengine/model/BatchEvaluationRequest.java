package com.ruleengine.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

/** Request containing rules evaluated against shared input data. */
public class BatchEvaluationRequest {

    @NotEmpty(message = "Rules list must not be empty")
    @Valid
    private List<RuleDefinition> rules;

    @NotNull(message = "Input data must not be null")
    private Map<String, Object> data;

    // @clause:ASHOK-2701:REQ-001 accepts optional ordering criteria on the existing batch request.
    // @clause:ASHOK-2701:REQ-003 keeps the filter optional for backward-compatible evaluation.
    @Valid
    private PreFilter preFilter;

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

    /** Returns the optional pre-filter configuration. */
    public PreFilter getPreFilter() {
        return preFilter;
    }

    /** Sets the optional pre-filter configuration. */
    public void setPreFilter(PreFilter preFilter) {
        this.preFilter = preFilter;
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
