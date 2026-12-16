package com.ruleengine.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.AssertTrue;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;
import java.util.Map;

public class BatchEvaluationRequest {

    @NotEmpty(message = "Rules list must not be empty")
    @Valid
    private List<RuleDefinition> rules;

    private Map<String, Object> data;

    private List<Map<String, Object>> rows;

    private List<String> primaryKeyFields;

    private boolean stopOnFirstMatch = false;

    private boolean includeTrace = true;

    public BatchEvaluationRequest() {
    }

    // @clause:GX-STORY:REQ-001
    // Ordered row input is retained as a separate batch contract field.
    // @clause:GX-STORY:REQ-003
    // Named primary-key fields are retained for metadata association.
    // @clause:GX-STORY:REQ-004
    // Configurable primary-key field names are supplied by the evaluation context.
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

    public List<Map<String, Object>> getRows() {
        return rows;
    }

    public void setRows(List<Map<String, Object>> rows) {
        this.rows = rows;
    }

    public List<String> getPrimaryKeyFields() {
        return primaryKeyFields;
    }

    public void setPrimaryKeyFields(List<String> primaryKeyFields) {
        this.primaryKeyFields = primaryKeyFields;
    }

    @JsonIgnore
    @AssertTrue(message = "Either data or rows must be provided")
    public boolean isInputShapeValid() {
        return data != null || rows != null;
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
