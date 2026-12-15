package com.ruleengine.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record EvaluationResponse(
        String ruleId,
        String ruleName,
        int priority,
        boolean enabled,
        boolean matched,
        Map<String, Object> output,
        double evaluationTimeMs,
        ConditionTrace trace,
        List<RowEvaluationResult> rowResults
) {
    public EvaluationResponse(
            String ruleId,
            String ruleName,
            int priority,
            boolean enabled,
            boolean matched,
            Map<String, Object> output,
            double evaluationTimeMs,
            ConditionTrace trace
    ) {
        this(ruleId, ruleName, priority, enabled, matched, output, evaluationTimeMs, trace, null);
    }

    public record RowEvaluationResult(
            Map<String, Object> row,
            EvaluationResponse evaluation
    ) {
    }
}
