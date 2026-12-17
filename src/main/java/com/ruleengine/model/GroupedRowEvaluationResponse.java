package com.ruleengine.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record GroupedRowEvaluationResponse(
        Map<String, Object> keyMetadata,
        boolean matched,
        Map<String, Object> output,
        ConditionTrace trace
) {
}
