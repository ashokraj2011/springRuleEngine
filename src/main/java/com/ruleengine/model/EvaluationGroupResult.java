package com.ruleengine.model;

import java.util.Map;

// @clause:DEC-17-2:AC-003
// Each result includes row-specific customer and account metadata.
public record EvaluationGroupResult(
        Map<String, Object> metadata,
        EvaluationResponse result
) {
}
