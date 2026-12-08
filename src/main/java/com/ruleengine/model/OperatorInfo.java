package com.ruleengine.model;

import java.util.List;

public record OperatorInfo(
        String name,
        List<String> aliases,
        boolean requiresValue,
        String description
) {
}
