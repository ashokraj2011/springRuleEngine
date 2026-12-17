package com.ruleengine.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record GroupedEvaluationResponse(
        boolean groupMatched,
        List<GroupedRowEvaluationResponse> rows
) {
}
