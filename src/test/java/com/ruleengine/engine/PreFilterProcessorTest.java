package com.ruleengine.engine;

import com.ruleengine.model.PreFilter;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PreFilterProcessorTest {

    private final PreFilterProcessor processor =
            new PreFilterProcessor(new FieldResolver(), new ValueComparator());

    // @ac:ASHOK-2701:REQ-001 proves ascending ordering and stable equal-key order over varied inputs.
    @Test
    void p1OrdersSupportedValuesStablyAcrossSeededInputs() {
        Random random = new Random(1337);
        for (int iteration = 0; iteration < 200; iteration++) {
            List<Map<String, Object>> input = new ArrayList<>();
            int size = 1 + random.nextInt(20);
            for (int row = 0; row < size; row++) {
                input.add(row("row-" + row, random.nextInt(7) - 3));
            }

            List<Map<String, Object>> expected = new ArrayList<>(input);
            expected.sort(Comparator.comparingInt(row -> ((Number) row.get("score")).intValue()));
            Map<String, Object> filtered = processor.apply(data(input),
                    filter("rows", "score", size, PreFilter.Selection.FIRST));

            assertEquals(expected, rows(filtered), "iteration " + iteration);
        }
    }

    // @ac:ASHOK-2701:REQ-002 proves first and last selections match the requested ordered slice.
    @Test
    void p2SelectsTheRequestedStablePrefixOrSuffixAcrossSeededInputs() {
        Random random = new Random(1338);
        for (int iteration = 0; iteration < 200; iteration++) {
            List<Map<String, Object>> input = new ArrayList<>();
            int size = 1 + random.nextInt(20);
            for (int row = 0; row < size; row++) {
                input.add(row("row-" + row, random.nextInt(11) - 5));
            }
            List<Map<String, Object>> ordered = new ArrayList<>(input);
            ordered.sort(Comparator.comparingInt(row -> ((Number) row.get("score")).intValue()));
            int n = random.nextInt(size + 1);
            PreFilter.Selection selection = random.nextBoolean()
                    ? PreFilter.Selection.FIRST
                    : PreFilter.Selection.LAST;
            int from = selection == PreFilter.Selection.FIRST ? 0 : size - n;
            int to = selection == PreFilter.Selection.FIRST ? n : size;

            Map<String, Object> filtered = processor.apply(data(input),
                    filter("rows", "score", n, selection));

            assertEquals(ordered.subList(from, to), rows(filtered), "iteration " + iteration);
        }
    }

    // @ac:ASHOK-2701:REQ-005 proves zero and oversized N behavior over seeded inputs.
    @Test
    void p3HandlesZeroAndOversizedNAcrossSeededInputs() {
        Random random = new Random(1339);
        for (int iteration = 0; iteration < 200; iteration++) {
            List<Map<String, Object>> input = new ArrayList<>();
            int size = random.nextInt(21);
            for (int row = 0; row < size; row++) {
                input.add(row("row-" + row, random.nextInt(9)));
            }
            int n = iteration % 2 == 0 ? 0 : size + 1 + random.nextInt(20);
            PreFilter.Selection selection = iteration % 3 == 0
                    ? PreFilter.Selection.FIRST
                    : PreFilter.Selection.LAST;

            Map<String, Object> filtered = processor.apply(data(input),
                    filter("rows", "score", n, selection));
            List<Map<String, Object>> selected = rows(filtered);

            if (n == 0) {
                assertTrue(selected.isEmpty(), "iteration " + iteration);
            } else {
                List<Map<String, Object>> expected = new ArrayList<>(input);
                expected.sort(Comparator.comparingInt(row -> ((Number) row.get("score")).intValue()));
                assertEquals(expected, selected, "iteration " + iteration);
            }
        }
    }

    // @ac:ASHOK-2701:REQ-001 checks the comparator's supported temporal and string ordering types.
    @Test
    void ordersTemporalAndStringValuesAndRetainsInputOrderForTies() {
        List<Map<String, Object>> temporal = List.of(
                Map.of("id", "later", "date", "2025-02-01"),
                Map.of("id", "earlier", "date", "2025-01-01"),
                Map.of("id", "same-date", "date", "2025-01-01"));
        assertEquals(List.of("earlier", "same-date", "later"),
                ids(processor.apply(data(temporal), filter("rows", "date", 3, PreFilter.Selection.FIRST))));

        List<Map<String, Object>> strings = List.of(
                row("z", "zebra"),
                row("b", "bee"),
                row("a", "apple"));
        assertEquals(List.of("a", "b", "z"),
                ids(processor.apply(data(strings), filter("rows", "score", 3, PreFilter.Selection.FIRST))));

        List<Map<String, Object>> caseSensitive = List.of(
                row("lower", "a"),
                row("upper", "A"));
        assertEquals(List.of("upper", "lower"),
                ids(processor.apply(data(caseSensitive),
                        filter("rows", "score", 2, PreFilter.Selection.FIRST))));
    }

    // @ac:ASHOK-2701:REQ-004 rejects malformed settings and row values before evaluation.
    @Test
    void rejectsInvalidFilterConfigurationAndUnsupportedSortValues() {
        List<Map<String, Object>> input = List.of(row("one", 1));
        assertThrows(PreFilterException.class,
                () -> processor.apply(data(input), filter("rows", "score", -1, PreFilter.Selection.FIRST)));
        assertThrows(PreFilterException.class,
                () -> processor.apply(data(input), filter("missing", "score", 1, PreFilter.Selection.FIRST)));
        assertThrows(PreFilterException.class,
                () -> processor.apply(data(input), filter("rows", "absent", 1, PreFilter.Selection.FIRST)));
        assertThrows(PreFilterException.class,
                () -> processor.apply(null, filter("rows", "score", 1, PreFilter.Selection.FIRST)));
        assertThrows(PreFilterException.class,
                () -> processor.apply(data(List.of(row("bool", true))),
                        filter("rows", "score", 1, PreFilter.Selection.FIRST)));
        assertThrows(PreFilterException.class,
                () -> processor.apply(data(List.of(
                                row("number", 1),
                                row("date", "2025-01-01"))),
                        filter("rows", "score", 2, PreFilter.Selection.FIRST)));
    }

    // @ac:ASHOK-2701:AC-001 exercises the complete approved behavior in unit tests.
    @Test
    void acceptanceBehaviorPreservesCopyAndNoFilterSemantics() {
        List<Map<String, Object>> input = List.of(row("high", 9), row("low", 2));
        Map<String, Object> original = data(input);

        assertSame(original, processor.apply(original, null));
        assertEquals(List.of("low"), ids(processor.apply(original,
                filter("rows", "score", 1, PreFilter.Selection.FIRST))));
        assertEquals(List.of("high"), ids(processor.apply(original,
                filter("rows", "score", 1, PreFilter.Selection.LAST))));
        assertEquals(List.of("low", "high"), ids(processor.apply(original,
                filter("rows", "score", 3, PreFilter.Selection.FIRST))));
        assertEquals(List.of(), ids(processor.apply(original,
                filter("rows", "score", 0, PreFilter.Selection.LAST))));
        assertEquals(input, rows(original));
    }

    private static PreFilter filter(String collectionField, String sortAttribute, int n,
                                    PreFilter.Selection selection) {
        PreFilter filter = new PreFilter();
        filter.setCollectionField(collectionField);
        filter.setSortAttribute(sortAttribute);
        filter.setN(n);
        filter.setSelection(selection);
        return filter;
    }

    private static Map<String, Object> data(List<?> rows) {
        return new LinkedHashMap<>(Map.of("rows", rows));
    }

    private static Map<String, Object> row(String id, Object score) {
        return Map.of("id", id, "score", score);
    }

    private static List<Map<String, Object>> rows(Map<String, Object> data) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Object item : (List<?>) data.get("rows")) {
            if (!(item instanceof Map<?, ?> rawRow)) {
                throw new AssertionError("Expected each selected item to be an object");
            }
            Map<String, Object> row = new LinkedHashMap<>();
            for (Map.Entry<?, ?> entry : rawRow.entrySet()) {
                if (!(entry.getKey() instanceof String key)) {
                    throw new AssertionError("Expected row keys to be strings");
                }
                row.put(key, entry.getValue());
            }
            rows.add(row);
        }
        return rows;
    }

    private static List<String> ids(Map<String, Object> data) {
        return rows(data).stream().map(row -> (String) row.get("id")).toList();
    }
}
