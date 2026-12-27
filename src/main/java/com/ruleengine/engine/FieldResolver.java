package com.ruleengine.engine;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resolves dot-notation and bracket-notation paths against JSON-deserialized Map/List data.
 * Examples:
 * - "age"
 * - "customer.address.city"
 * - "$.order.items[0].price"
 * - "order.items[*].category" (projects all matching element values into a List)
 */
@Component
public class FieldResolver {

    private static final Pattern SEGMENT_PATTERN = Pattern.compile("^([^\\[\\]]+)?(?:\\[(\\*|\\d+)])?$");

    public record ResolvedField(boolean exists, Object value, boolean wildcardProjection) {
        public static ResolvedField missing() {
            return new ResolvedField(false, null, false);
        }

        public static ResolvedField found(Object value) {
            return new ResolvedField(true, value, false);
        }

        public static ResolvedField projected(List<Object> values) {
            return new ResolvedField(true, values, true);
        }
    }

    public ResolvedField resolve(Map<String, Object> data, String rawPath) {
        // @clause:DEC-27:AC-001 Resolves nested, indexed, and wildcard paths used by grouped row evaluation.
        // @clause:DEC-27:REQ-002 Preserves legacy path resolution while supporting grouped nested field paths.
        if (data == null || rawPath == null || rawPath.isBlank()) {
            return ResolvedField.missing();
        }
        String path = rawPath.trim();
        if (path.startsWith("$.")) {
            path = path.substring(2);
        } else if (path.equals("$")) {
            return ResolvedField.found(data);
        }
        if (path.isBlank()) {
            return ResolvedField.missing();
        }
        if (hasUnbalancedBrackets(path)) {
            return ResolvedField.missing();
        }

        String[] segments = path.split("\\.");
        return resolveSegments(data, segments, 0);
    }

    private ResolvedField resolveSegments(Object current, String[] segments, int index) {
        if (index >= segments.length) {
            return ResolvedField.found(current);
        }
        if (current == null) {
            return ResolvedField.missing();
        }

        String segment = segments[index].trim();
        Matcher matcher = SEGMENT_PATTERN.matcher(segment);
        if (!matcher.matches()) {
            return ResolvedField.missing();
        }

        String key = matcher.group(1);
        String bracket = matcher.group(2);

        Object next = current;

        if (key != null && !key.isEmpty()) {
            if (next instanceof Map<?, ?> map) {
                if (!map.containsKey(key)) {
                    return ResolvedField.missing();
                }
                next = map.get(key);
            } else if (next instanceof List<?> list && isNonNegativeInteger(key)) {
                int idx = Integer.parseInt(key);
                if (idx >= list.size()) {
                    return ResolvedField.missing();
                }
                next = list.get(idx);
            } else {
                return ResolvedField.missing();
            }
        }

        if (bracket != null) {
            if ("*".equals(bracket)) {
                if (!(next instanceof Collection<?> collection)) {
                    return ResolvedField.missing();
                }
                List<Object> projected = new ArrayList<>();
                boolean anyFound = false;
                for (Object item : collection) {
                    ResolvedField childResult = resolveSegments(item, segments, index + 1);
                    if (childResult.exists()) {
                        anyFound = true;
                        if (childResult.wildcardProjection() && childResult.value() instanceof List<?> nested) {
                            projected.addAll(nested);
                        } else {
                            projected.add(childResult.value());
                        }
                    }
                }
                return anyFound || collection.isEmpty()
                        ? ResolvedField.projected(projected)
                        : ResolvedField.missing();
            } else {
                if (!(next instanceof List<?> list)) {
                    return ResolvedField.missing();
                }
                int idx = Integer.parseInt(bracket);
                if (idx < 0 || idx >= list.size()) {
                    return ResolvedField.missing();
                }
                next = list.get(idx);
            }
        }

        return resolveSegments(next, segments, index + 1);
    }

    private boolean isNonNegativeInteger(String s) {
        if (s == null || s.isEmpty()) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private boolean hasUnbalancedBrackets(String path) {
        int balance = 0;
        for (int i = 0; i < path.length(); i++) {
            if (path.charAt(i) == '[') {
                balance++;
            } else if (path.charAt(i) == ']' && --balance < 0) {
                return true;
            }
        }
        return balance != 0;
    }
}
