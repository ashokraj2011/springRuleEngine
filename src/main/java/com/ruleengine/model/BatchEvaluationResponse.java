package com.ruleengine.model;

import java.util.List;

public record BatchEvaluationResponse(
        int totalEvaluated,
        int matchedCount,
        List<String> matchedRuleNames,
        List<EvaluationResponse> results,
        double totalEvaluationTimeMs
) {
}
