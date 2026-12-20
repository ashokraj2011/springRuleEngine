package com.ruleengine.model;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public class EvaluationGroupRow {

    // @clause:DEC-20-1:REQ-001 Keep the row's evaluated attributes separate from its identity metadata.
    @NotEmpty
    private Map<String, Object> metadata;

    @NotNull
    private Map<String, Object> attributes;

    public EvaluationGroupRow() {
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }

    public Map<String, Object> getAttributes() {
        return attributes;
    }

    public void setAttributes(Map<String, Object> attributes) {
        this.attributes = attributes;
    }
}
