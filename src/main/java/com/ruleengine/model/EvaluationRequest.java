package com.ruleengine.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

public class EvaluationRequest {

    @NotNull(message = "Rule definition must not be null")
    @Valid
    private RuleDefinition rule;

    @NotNull(message = "Input data must not be null")
    private Object data;

    private List<String> groupingKeys;

    private boolean includeTrace = true;

    public EvaluationRequest() {
    }

    public EvaluationRequest(RuleDefinition rule, Object data, boolean includeTrace) {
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

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    // @property-none: Accessor returns the configured request data without transformation.
    public List<String> getGroupingKeys() {
        return groupingKeys;
    }

    public void setGroupingKeys(List<String> groupingKeys) {
        this.groupingKeys = groupingKeys;
    }

    // @property-none: A request-shape discriminator is fully covered by grouped and legacy API examples.
    public boolean isGrouped() {
        return data instanceof List<?> || (groupingKeys != null && !groupingKeys.isEmpty());
    }

    public boolean isIncludeTrace() {
        return includeTrace;
    }

    public void setIncludeTrace(boolean includeTrace) {
        this.includeTrace = includeTrace;
    }
}
