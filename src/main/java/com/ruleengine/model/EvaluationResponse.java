package com.ruleengine.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;
import java.util.List;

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
        List<GroupedEvaluationResult> groupedResults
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
}
