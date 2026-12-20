package com.ruleengine.model;

import java.util.List;

public record EvaluationGroupResponse(
        String namespace,
        List<EvaluationGroupResult> results
) {
}
