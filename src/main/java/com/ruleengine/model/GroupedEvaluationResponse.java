package com.ruleengine.model;

import java.util.List;

// @clause:ASHOK-101:REQ-002
public record GroupedEvaluationResponse(String namespace, List<Boolean> matches) {

    public GroupedEvaluationResponse {
        matches = List.copyOf(matches);
    }
}
