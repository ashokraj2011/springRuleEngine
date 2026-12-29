package com.ruleengine.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class RuleDefinition {

    private String id;

    @NotBlank(message = "Rule name must not be blank")
    private String name;

    private String description;

    // @clause:TASK-1:REQ-001 Carries the field used to order records for filtered evaluation.
    private String sortField;

    private int priority = 0;

    private boolean enabled = true;

    @NotNull(message = "Rule condition must not be null")
    private ConditionNode condition;

    private Map<String, Object> onMatch;

    private Map<String, Object> onNoMatch;

    private Map<String, Object> metadata;

    public RuleDefinition() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSortField() {
        return sortField;
    }

    public void setSortField(String sortField) {
        this.sortField = sortField;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public ConditionNode getCondition() {
        return condition;
    }

    public void setCondition(ConditionNode condition) {
        this.condition = condition;
    }

    public Map<String, Object> getOnMatch() {
        return onMatch;
    }

    public void setOnMatch(Map<String, Object> onMatch) {
        this.onMatch = onMatch;
    }

    public Map<String, Object> getOnNoMatch() {
        return onNoMatch;
    }

    public void setOnNoMatch(Map<String, Object> onNoMatch) {
        this.onNoMatch = onNoMatch;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }
}
