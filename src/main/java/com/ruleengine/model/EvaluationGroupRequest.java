package com.ruleengine.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

// @clause:DEC-17-2:REQ-003
// The request carries primary-key metadata fields for each evaluated row.
public class EvaluationGroupRequest {

    @NotNull(message = "Rule definition must not be null")
    @Valid
    private RuleDefinition rule;

    @NotNull(message = "Evaluation rows must not be null")
    private List<Map<String, Object>> rows;

    private List<String> metadataFields;

    private boolean includeTrace = true;

    public EvaluationGroupRequest() {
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

    public List<String> getMetadataFields() {
        return metadataFields;
    }

    public void setMetadataFields(List<String> metadataFields) {
        this.metadataFields = metadataFields;
    }

    public boolean isIncludeTrace() {
        return includeTrace;
    }

    public void setIncludeTrace(boolean includeTrace) {
        this.includeTrace = includeTrace;
    }
}
