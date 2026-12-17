package com.ruleengine.model;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Locale;

public enum LogicalOperator {
    ALL,
    ANY,
    NOT,
    EVALUATION_GROUP;

    @JsonCreator
    public static LogicalOperator fromValue(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String normalized = raw.trim().toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "ALL", "AND" -> ALL;
            case "ANY", "OR" -> ANY;
            case "NOT", "NONE" -> NOT;
            case "EVALUATION_GROUP", "EVAL_GROUP" -> EVALUATION_GROUP;
            default -> throw new IllegalArgumentException(
                    "Unsupported logical operator: '" + raw + "'. Supported values: ALL (AND), ANY (OR), NOT, EVALUATION_GROUP");
        };
    }
}
