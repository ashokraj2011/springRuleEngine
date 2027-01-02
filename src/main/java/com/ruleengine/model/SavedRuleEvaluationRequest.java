package com.ruleengine.model;

import jakarta.validation.constraints.NotNull;

import java.util.Map;

/** Request data and options for evaluating one or more stored rules. */
public class SavedRuleEvaluationRequest {

    @NotNull(message = "Input data must not be null")
    private Map<String, Object> data;

    // @clause:ASHOK-2701:REQ-001 accepts optional ordering criteria for stored-rule requests.
    // @clause:ASHOK-2701:REQ-003 keeps the filter optional for backward-compatible evaluation.
    @jakarta.validation.Valid
    private PreFilter preFilter;

    private boolean includeTrace = true;

    private boolean stopOnFirstMatch = false;

    public SavedRuleEvaluationRequest() {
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

    public boolean isStopOnFirstMatch() {
        return stopOnFirstMatch;
    }

    public void setStopOnFirstMatch(boolean stopOnFirstMatch) {
        this.stopOnFirstMatch = stopOnFirstMatch;
    }
}
