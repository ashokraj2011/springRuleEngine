package com.ruleengine.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

public class GroupedEvaluationRequest {

    @NotNull(message = "Rule must not be null")
    @Valid
    private RuleDefinition rule;

    @NotNull(message = "Rows must not be null")
    private List<Map<String, Object>> rows;

    @NotEmpty(message = "Grouping keys must not be empty")
    private List<String> groupingKeys;

    private boolean includeTrace;

    public RuleDefinition getRule() {
        return rule;
    }

    public void setRule(RuleDefinition rule) {
        this.rule = rule;
    }

    public List<Map<String, Object>> getRows() {
        return rows;
    }

    public void setRows(List<Map<String, Object>> rows) {
        this.rows = rows;
    }

    public List<String> getGroupingKeys() {
        return groupingKeys;
    }

    public void setGroupingKeys(List<String> groupingKeys) {
        this.groupingKeys = groupingKeys;
    }

    public boolean isIncludeTrace() {
        return includeTrace;
    }

    public void setIncludeTrace(boolean includeTrace) {
        this.includeTrace = includeTrace;
    }
}
