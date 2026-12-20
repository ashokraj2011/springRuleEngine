package com.ruleengine.model;

import java.util.Map;

public record EvaluationGroupResult(
        Map<String, Object> metadata,
        boolean matched
) {
}
