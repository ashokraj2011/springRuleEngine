package com.ruleengine.model;

import java.util.List;

// @clause:DEC-17-2:AC-003
// Distinct account rows keep independent outcomes and primary-key metadata.
public record BatchEvaluationResponse(
        int totalEvaluated,
        int matchedCount,
        List<String> matchedRuleNames,
        List<EvaluationResponse> results,
        double totalEvaluationTimeMs
) {
}
