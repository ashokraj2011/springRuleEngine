package com.ruleengine.model;

import java.util.Map;

public record FieldReference(
        String name,
        String namespace,
        String datasource,
        String evaluationGroup
) {
    // @clause:YXZ:REQ-002 Normalize both legacy and structured rule field representations.
    public static FieldReference from(Object value) {
        if (value instanceof String field) {
            return new FieldReference(field, null, null, null);
        }
        if (value instanceof Map<?, ?> map) {
            return new FieldReference(
                    stringValue(map.get("name")),
                    stringValue(map.get("namespace")),
                    stringValue(map.get("datasource")),
                    stringValue(map.get("evaluation_group"))
            );
        }
        return new FieldReference(null, null, null, null);
    }

    private static String stringValue(Object value) {
        return value == null ? null : value.toString();
    }
}
