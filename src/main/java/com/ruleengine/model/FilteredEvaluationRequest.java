package com.ruleengine.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;
import java.util.Map;

public class FilteredEvaluationRequest {

    public enum SortOrder {
        ASC,
        DESC
    }

    public enum SelectionEnd {
        FIRST,
        LAST
    }

    @NotNull(message = "Rule definition must not be null")
    @Valid
    private RuleDefinition rule;

    @NotEmpty(message = "Input records must not be empty")
    private List<Map<String, Object>> records;

    @NotNull(message = "Sort order must not be null")
    private SortOrder sortOrder;

    @NotNull(message = "Selection end must not be null")
    private SelectionEnd selectionEnd;

    @Positive(message = "N must be greater than zero")
    private int n;

    private boolean includeTrace = true;

    public RuleDefinition getRule() {
        return rule;
    }

    public void setRule(RuleDefinition rule) {
        this.rule = rule;
    }

    public List<Map<String, Object>> getRecords() {
        return records;
    }

    public void setRecords(List<Map<String, Object>> records) {
        this.records = records;
    }

    public SortOrder getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(SortOrder sortOrder) {
        this.sortOrder = sortOrder;
    }

    public SelectionEnd getSelectionEnd() {
        return selectionEnd;
    }

    public void setSelectionEnd(SelectionEnd selectionEnd) {
        this.selectionEnd = selectionEnd;
    }

    public int getN() {
        return n;
    }

    public void setN(int n) {
        this.n = n;
    }

    public boolean isIncludeTrace() {
        return includeTrace;
    }

    public void setIncludeTrace(boolean includeTrace) {
        this.includeTrace = includeTrace;
    }
}
