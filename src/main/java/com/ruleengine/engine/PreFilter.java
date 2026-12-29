package com.ruleengine.engine;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PreFilter {

    private PreFilter() {
    }

    // @clause:PRE-FILTER:REQ-002 sort and select data.items in configured order.
    // @clause:PRE-FILTER:REQ-003 keep ties stable and missing values at the end.
    // @clause:PRE-FILTER:REQ-004 reject negative limits before rule evaluation.
    // @clause:PRE-FILTER:AC-002 return an empty items collection for a zero limit.
    public static Map<String, Object> apply(Map<String, Object> data, com.ruleengine.model.PreFilter config) {
        if (config == null) {
            return data;
        }
        if (config.getLimit() < 0) {
            throw new RuleValidationException(List.of("Pre-filter limit must not be negative"));
        }

        Map<String, Object> result = data == null
                ? new LinkedHashMap<>()
                : new LinkedHashMap<>(data);
        Object itemsValue = result.get("items");
        if (!(itemsValue instanceof List<?> items)) {
            throw new RuleValidationException(List.of("Pre-filter data.items must be a list"));
        }

        List<Object> sorted = new ArrayList<>(items);
        sorted.sort(comparator(config));

        int limit = Math.min(config.getLimit(), sorted.size());
        List<Object> selected;
        if (config.getSelection() == com.ruleengine.model.PreFilter.Selection.LAST) {
            int fromIndex = sorted.size() - limit;
            selected = limit == 0 ? List.of() : new ArrayList<>(sorted.subList(fromIndex, sorted.size()));
        } else {
            selected = limit == 0 ? List.of() : new ArrayList<>(sorted.subList(0, limit));
        }
        result.put("items", selected);
        return result;
    }

    private static Comparator<Object> comparator(com.ruleengine.model.PreFilter config) {
        return (left, right) -> {
            Object leftValue = resolve(left, config.getSortAttribute());
            Object rightValue = resolve(right, config.getSortAttribute());
            if (leftValue == null && rightValue == null) {
                return 0;
            }
            if (leftValue == null) {
                return 1;
            }
            if (rightValue == null) {
                return -1;
            }

            int compared = compareValues(leftValue, rightValue);
            if (config.getSortDirection() == com.ruleengine.model.PreFilter.SortDirection.DESC) {
                compared = -compared;
            }
            return compared;
        };
    }

    private static Object resolve(Object item, String attribute) {
        if (!(item instanceof Map<?, ?> map) || attribute == null) {
            return null;
        }
        Object current = map;
        for (String segment : attribute.split("\\.")) {
            if (!(current instanceof Map<?, ?> currentMap)) {
                return null;
            }
            if (!currentMap.containsKey(segment)) {
                return null;
            }
            current = currentMap.get(segment);
        }
        return current;
    }

    private static int compareValues(Object left, Object right) {
        if (left instanceof Number leftNumber && right instanceof Number rightNumber) {
            return new BigDecimal(leftNumber.toString()).compareTo(new BigDecimal(rightNumber.toString()));
        }
        if (left instanceof String leftString && right instanceof String rightString) {
            return leftString.compareTo(rightString);
        }
        return left.toString().compareTo(right.toString());
    }
}
