package com.ruleengine.model;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.List;
import java.util.Locale;

public enum ComparisonOperator {
    EQUALS(List.of("EQ", "=="), true, "Checks if the field value equals the expected value"),
    NOT_EQUALS(List.of("NEQ", "!="), true, "Checks if the field value does not equal the expected value"),
    GREATER_THAN(List.of("GT", ">"), true, "Checks if the field value is greater than the expected value (numbers, ISO dates/times, or strings)"),
    GREATER_THAN_OR_EQUALS(List.of("GTE", ">="), true, "Checks if the field value is greater than or equal to the expected value"),
    LESS_THAN(List.of("LT", "<"), true, "Checks if the field value is less than the expected value"),
    LESS_THAN_OR_EQUALS(List.of("LTE", "<="), true, "Checks if the field value is less than or equal to the expected value"),
    BETWEEN(List.of(), true, "Checks if the field value falls inclusively within a 2-element [min, max] range"),
    CONTAINS(List.of(), true, "Checks if a string contains a substring, or a collection contains an element"),
    NOT_CONTAINS(List.of(), true, "Checks if a string does not contain a substring, or a collection does not contain an element"),
    STARTS_WITH(List.of(), true, "Checks if a string starts with the expected prefix"),
    ENDS_WITH(List.of(), true, "Checks if a string ends with the expected suffix"),
    MATCHES_REGEX(List.of("REGEX"), true, "Checks if a string matches the expected regular expression"),
    IN(List.of(), true, "Checks if the field value is present in the expected list of values"),
    NOT_IN(List.of(), true, "Checks if the field value is not present in the expected list of values"),
    CONTAINS_ALL(List.of(), true, "Checks if a collection field contains all elements of the expected list"),
    CONTAINS_ANY(List.of(), true, "Checks if a collection field contains at least one element of the expected list"),
    HAS_NON_OF(List.of(), true, "Checks if a collection field contains none of the expected list values"),
    SIZE_EQUALS(List.of("SIZE_EQ"), true, "Checks if the length/size of a collection, map, or string equals the expected number"),
    SIZE_GREATER_THAN(List.of("SIZE_GT"), true, "Checks if the length/size of a collection, map, or string is greater than the expected number"),
    SIZE_LESS_THAN(List.of("SIZE_LT"), true, "Checks if the length/size of a collection, map, or string is less than the expected number"),
    EXISTS(List.of(), false, "Checks if the field path exists in the input data (even if its value is null)"),
    NOT_EXISTS(List.of(), false, "Checks if the field path does not exist in the input data"),
    IS_NULL(List.of(), false, "Checks if the field value is null or missing"),
    IS_NOT_NULL(List.of(), false, "Checks if the field exists and its value is not null"),
    IS_EMPTY(List.of(), false, "Checks if the field is null, blank string, empty collection, or empty map"),
    IS_NOT_EMPTY(List.of(), false, "Checks if the field is a non-blank string, non-empty collection, or non-empty map");

    private final List<String> aliases;
    private final boolean requiresValue;
    private final String description;

    ComparisonOperator(List<String> aliases, boolean requiresValue, String description) {
        this.aliases = aliases;
        this.requiresValue = requiresValue;
        this.description = description;
    }

    public List<String> getAliases() {
        return aliases;
    }

    public boolean requiresValue() {
        return requiresValue;
    }

    public String getDescription() {
        return description;
    }

    @JsonCreator
    public static ComparisonOperator fromValue(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String normalized = raw.trim().toUpperCase(Locale.ROOT);
        for (ComparisonOperator op : values()) {
            if (op.name().equals(normalized) || op.aliases.contains(normalized)) {
                return op;
            }
        }
        throw new IllegalArgumentException("Unsupported comparison operator: '" + raw + "'");
    }
}
