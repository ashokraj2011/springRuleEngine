package com.ruleengine.model;

import java.util.List;

// @clause:EVALUATION-GROUPS-5:AC-001
// @clause:EVALUATION-GROUPS-5:REQ-002
public record GroupEvaluationResponse(List<Boolean> results) {
}
