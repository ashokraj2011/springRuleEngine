package com.ruleengine.model;

import java.util.Map;

public record GroupedEvaluationResult(
        Map<String, Object> metadata,
        boolean matched
) {
}
