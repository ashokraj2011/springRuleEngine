package com.ruleengine.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class EvaluationGroupRequest {

    @NotNull
    @Valid
    private RuleDefinition rule;

    @NotBlank
    private String namespace;

    @NotNull
    @Valid
    private List<@NotNull @Valid EvaluationGroupRow> rows;

    public EvaluationGroupRequest() {
    }

    public RuleDefinition getRule() {
        return rule;
    }

    public void setRule(RuleDefinition rule) {
        this.rule = rule;
    }

    public String getNamespace() {
        return namespace;
    }

    public void setNamespace(String namespace) {
        this.namespace = namespace;
    }

    public List<EvaluationGroupRow> getRows() {
        return rows;
    }

    public void setRows(List<EvaluationGroupRow> rows) {
        this.rows = rows;
    }
}
