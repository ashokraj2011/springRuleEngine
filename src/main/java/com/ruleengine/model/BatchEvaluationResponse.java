package com.ruleengine.model;

import java.util.List;
import java.util.Map;

public record BatchEvaluationResponse(
        int totalEvaluated,
        int matchedCount,
        List<String> matchedRuleNames,
        List<EvaluationResponse> results,
        double totalEvaluationTimeMs,
        List<Map<String, Object>> rowMetadata,
        List<List<EvaluationResponse>> rowResults
) {
    // @clause:GX-STORY:REQ-001
    // Nested row results preserve each independent batch outcome.
    // @clause:GX-STORY:REQ-003
    // Row metadata remains positionally associated with nested evaluation results.
    public BatchEvaluationResponse(
            int totalEvaluated,
            int matchedCount,
            List<String> matchedRuleNames,
            List<EvaluationResponse> results,
            double totalEvaluationTimeMs
    ) {
        this(totalEvaluated, matchedCount, matchedRuleNames, results, totalEvaluationTimeMs, List.of(), List.of());
    }
}
