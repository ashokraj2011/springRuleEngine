package com.ruleengine.model;

import java.util.List;

// @clause:EVAL-CCRE:REQ-002
public record RowEvaluationResponse(List<EvaluationResponse> results) {
}
