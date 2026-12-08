package com.ruleengine.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ConditionTrace(
        String nodeType,
        LogicalOperator logic,
        String field,
        ComparisonOperator operator,
        Object expectedValue,
        Object actualValue,
        boolean matched,
        String reason,
        List<ConditionTrace> children
) {
    public static ConditionTrace logical(
            LogicalOperator logic,
            boolean matched,
            String reason,
            List<ConditionTrace> children
    ) {
        return new ConditionTrace("LOGICAL", logic, null, null, null, null, matched, reason, children);
    }

    public static ConditionTrace leaf(
            String field,
            ComparisonOperator operator,
            Object expectedValue,
            Object actualValue,
            boolean matched,
            String reason
    ) {
        return new ConditionTrace("LEAF", null, field, operator, expectedValue, actualValue, matched, reason, null);
    }
}
