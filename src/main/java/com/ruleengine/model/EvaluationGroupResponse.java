package com.ruleengine.model;

import java.util.List;

// @clause:DEC-17-2:REQ-002
// @clause:DEC-17-2:REQ-003
// The response reports independent outcomes while preserving each row metadata.
public record EvaluationGroupResponse(
        int totalEvaluated,
        List<EvaluationGroupResult> results
) {
}
