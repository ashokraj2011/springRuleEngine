package com.ruleengine.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

// @clause:EVALUATION-GROUPS-5:AC-001
// @clause:EVALUATION-GROUPS-5:REQ-002
public class GroupEvaluationRequest {

    @NotNull(message = "Rule definition must not be null")
    @Valid
    private RuleDefinition rule;

    @NotNull(message = "Rows must not be null")
    private List<Map<String, Object>> rows;

    public GroupEvaluationRequest() {
    }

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
}
