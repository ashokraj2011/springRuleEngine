package com.ruleengine.engine;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resolves ${path.to.field} placeholders inside rule output payloads (onMatch / onNoMatch).
 * - If a string value is purely "${some.path}", preserves the resolved native type (number, boolean, list, etc.).
 * - If embedded inside text ("Hello ${customer.name}"), interpolates the string representation.
 */
@Component
public class OutputTemplateResolver {

    private static final Pattern FULL_EXPRESSION = Pattern.compile("^\\$\\{([^{}]+)}$");
    private static final Pattern INLINE_EXPRESSION = Pattern.compile("\\$\\{([^{}]+)}");

    private final FieldResolver fieldResolver;

    public OutputTemplateResolver(FieldResolver fieldResolver) {
        this.fieldResolver = fieldResolver;
    }

    public Map<String, Object> resolveMap(Map<String, Object> template, Map<String, Object> data) {
        if (template == null) {
            return null;
        }
        Map<String, Object> resolved = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : template.entrySet()) {
            resolved.put(entry.getKey(), resolveValue(entry.getValue(), data));
        }
        return resolved;
    }

    @SuppressWarnings("unchecked")
    private Object resolveValue(Object value, Map<String, Object> data) {
        if (value == null) {
            return null;
        }
        if (value instanceof String str) {
            return resolveString(str, data);
        }
        if (value instanceof Map<?, ?> map) {
            return resolveMap((Map<String, Object>) map, data);
        }
        if (value instanceof List<?> list) {
            List<Object> result = new ArrayList<>(list.size());
            for (Object item : list) {
                result.add(resolveValue(item, data));
            }
            return result;
        }
        return value;
    }

    private Object resolveString(String text, Map<String, Object> data) {
        Matcher fullMatcher = FULL_EXPRESSION.matcher(text);
        if (fullMatcher.matches()) {
            String path = fullMatcher.group(1).trim();
            FieldResolver.ResolvedField resolved = fieldResolver.resolve(data, path);
            return resolved.exists() ? resolved.value() : text;
        }

        Matcher inlineMatcher = INLINE_EXPRESSION.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (inlineMatcher.find()) {
            String path = inlineMatcher.group(1).trim();
            FieldResolver.ResolvedField resolved = fieldResolver.resolve(data, path);
            String replacement = resolved.exists()
                    ? (resolved.value() == null ? "null" : String.valueOf(resolved.value()))
                    : inlineMatcher.group(0);
            inlineMatcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }
        inlineMatcher.appendTail(sb);
        return sb.toString();
    }
}
