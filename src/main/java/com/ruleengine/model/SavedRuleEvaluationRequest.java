package com.ruleengine.model;

import jakarta.validation.constraints.NotNull;

import java.util.Map;

public class SavedRuleEvaluationRequest {

    @NotNull(message = "Input data must not be null")
    private Map<String, Object> data;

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
