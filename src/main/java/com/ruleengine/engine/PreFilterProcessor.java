package com.ruleengine.engine;

import com.ruleengine.model.PreFilter;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

/** Applies an optional pre-filter to a rule-evaluation data map. */
@Component
public class PreFilterProcessor {

    private final FieldResolver fieldResolver;
    private final ValueComparator valueComparator;

    /** Creates a processor using the rule engine's path resolver and value comparator. */
    public PreFilterProcessor(FieldResolver fieldResolver, ValueComparator valueComparator) {
        this.fieldResolver = fieldResolver;
        this.valueComparator = valueComparator;
    }

    // @clause:ASHOK-2701:REQ-002 prepares the selected rows before any rule evaluator call.
    // @clause:ASHOK-2701:REQ-003 returns the original data unchanged when the optional filter is absent.
    /**
     * Returns data with the configured collection stably ordered and sliced.
     *
     * @param data evaluation input
     * @param preFilter optional selection configuration
     * @return unchanged data when no filter is supplied, otherwise a shallow copy with selected rows
     * @throws PreFilterException when the configuration or row values are invalid
     */
    public Map<String, Object> apply(Map<String, Object> data, PreFilter preFilter) {
        if (preFilter == null) {
            return data;
        }

        validateConfiguration(data, preFilter);
        Object value = data.get(preFilter.getCollectionField());
        if (!(value instanceof List<?> items)) {
            throw new PreFilterException("The configured collection field must contain a list");
        }

        List<SortableRow> rows = new ArrayList<>(items.size());
        for (Object item : items) {
            Map<String, Object> row = toStringKeyedMap(item);
            FieldResolver.ResolvedField sortValue =
                    fieldResolver.resolve(row, preFilter.getSortAttribute());
            if (!sortValue.exists() || sortValue.value() == null) {
                throw new PreFilterException("Every row must have a non-null sort attribute");
            }
            if (valueComparator.compare(sortValue.value(), sortValue.value(), true).isEmpty()) {
                throw new PreFilterException("Sort attribute values are not comparable");
            }
            rows.add(new SortableRow(item, sortValue.value()));
        }

        rows.sort(Comparator.comparing(
                SortableRow::sortValue,
                (left, right) -> compareValues(left, right)
        ));

        int size = rows.size();
        int n = preFilter.getN();
        // @clause:ASHOK-2701:REQ-005 bounds selection so zero is empty and oversized N keeps all rows.
        int from = preFilter.getSelection() == PreFilter.Selection.FIRST
                ? 0
                : Math.max(0, size - n);
        int to = preFilter.getSelection() == PreFilter.Selection.FIRST
                ? Math.min(n, size)
                : size;

        List<Object> selected = rows.subList(from, to).stream()
                .map(SortableRow::original)
                .toList();
        Map<String, Object> filteredData = new LinkedHashMap<>(data);
        filteredData.put(preFilter.getCollectionField(), selected);
        return filteredData;
    }

    // @clause:ASHOK-2701:REQ-004 rejects invalid settings before rule evaluation.
    private void validateConfiguration(Map<String, Object> data, PreFilter preFilter) {
        if (data == null) {
            throw new PreFilterException("Input data must not be null");
        }
        if (preFilter.getCollectionField() == null || preFilter.getCollectionField().isBlank()) {
            throw new PreFilterException("Collection field must not be blank");
        }
        if (preFilter.getSortAttribute() == null || preFilter.getSortAttribute().isBlank()) {
            throw new PreFilterException("Sort attribute must not be blank");
        }
        if (preFilter.getN() == null || preFilter.getN() < 0) {
            throw new PreFilterException("N must be a non-negative integer");
        }
        if (preFilter.getSelection() == null) {
            throw new PreFilterException("Selection must be FIRST or LAST");
        }
        if (!data.containsKey(preFilter.getCollectionField())) {
            throw new PreFilterException("Configured collection field does not exist");
        }
    }

    // @clause:ASHOK-2701:REQ-001 orders with evaluator-supported comparisons; List.sort preserves ties.
    private int compareValues(Object left, Object right) {
        OptionalInt comparison = valueComparator.compare(left, right, true);
        if (comparison.isEmpty()) {
            throw new PreFilterException("Sort attribute values are not comparable");
        }
        return comparison.getAsInt();
    }

    private Map<String, Object> toStringKeyedMap(Object item) {
        if (!(item instanceof Map<?, ?> row)) {
            throw new PreFilterException("Every item in the configured collection must be an object");
        }
        Map<String, Object> stringKeyed = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : row.entrySet()) {
            if (!(entry.getKey() instanceof String key)) {
                throw new PreFilterException("Row object keys must be strings");
            }
            stringKeyed.put(key, entry.getValue());
        }
        return stringKeyed;
    }

    private record SortableRow(Object original, Object sortValue) {
    }
}
