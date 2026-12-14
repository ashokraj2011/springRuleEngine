package com.ruleengine.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

// @clause:ASHOK-101:REQ-001
public record GroupedEvaluationRequest(
        @NotBlank(message = "Rule predicate must not be blank") String rule,
        @NotNull(message = "Input data must not be null")
        Map<String, List<Map<String, Object>>> data
) {
}
