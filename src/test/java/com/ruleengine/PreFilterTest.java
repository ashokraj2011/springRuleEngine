package com.ruleengine;

import com.ruleengine.engine.PreFilter;
import com.ruleengine.engine.RuleValidationException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PreFilterTest {

    // @ac:PRE-FILTER:REQ-002
    // @ac:PRE-FILTER:REQ-003
    // @ac:PRE-FILTER:AC-001
    @Test
    void sortsAscendingFirstNAndKeepsTiesStableWithMissingValuesLast() {
        com.ruleengine.model.PreFilter config = config("score", com.ruleengine.model.PreFilter.SortDirection.ASC,
                com.ruleengine.model.PreFilter.Selection.FIRST, 3);
        List<Object> items = new ArrayList<>(List.of(
                Map.of("id", "a", "score", 2),
                Map.of("id", "b", "score", 1),
                Map.of("id", "c", "score", 2),
                Map.of("id", "d"),
                Map.of("id", "e", "score", 3)));

        Map<String, Object> filtered = PreFilter.apply(Map.of("items", items), config);
        List<?> selected = (List<?>) filtered.get("items");

        assertEquals(List.of("b", "a", "c"), selected.stream()
                .map(item -> ((Map<?, ?>) item).get("id").toString())
                .toList());
    }

    // @ac:PRE-FILTER:REQ-002
    // @ac:PRE-FILTER:AC-001
    @Test
    void selectsLastNInDescendingOrder() {
        com.ruleengine.model.PreFilter config = config("score", com.ruleengine.model.PreFilter.SortDirection.DESC,
                com.ruleengine.model.PreFilter.Selection.LAST, 2);
        List<Object> items = List.of(
                Map.of("id", "a", "score", 1),
                Map.of("id", "b", "score", 3),
                Map.of("id", "c", "score", 2));

        Map<String, Object> filtered = PreFilter.apply(Map.of("items", items), config);
        List<?> selected = (List<?>) filtered.get("items");

        assertEquals(List.of("c", "a"), selected.stream()
                .map(item -> ((Map<?, ?>) item).get("id").toString())
                .toList());
    }

    // @ac:PRE-FILTER:AC-002
    // @ac:PRE-FILTER:AC-001
    @Test
    void zeroLimitReturnsNoItems() {
        com.ruleengine.model.PreFilter config = config("score", com.ruleengine.model.PreFilter.SortDirection.ASC,
                com.ruleengine.model.PreFilter.Selection.FIRST, 0);
        Map<String, Object> filtered = PreFilter.apply(Map.of("items",
                List.of(Map.of("score", 1))), config);

        assertTrue(((List<?>) filtered.get("items")).isEmpty());
    }

    // @ac:PRE-FILTER:REQ-004
    // @ac:PRE-FILTER:AC-001
    @Test
    void negativeLimitIsRejected() {
        com.ruleengine.model.PreFilter config = config("score", com.ruleengine.model.PreFilter.SortDirection.ASC,
                com.ruleengine.model.PreFilter.Selection.FIRST, -1);

        assertThrows(RuleValidationException.class,
                () -> PreFilter.apply(Map.of("items", List.of(Map.of("score", 1))), config));
    }

    // @ac:PRE-FILTER:REQ-002
    @Test
    void seededSelectionPropertyAcrossCollectionSizes() {
        Random random = new Random(1337L);
        for (int i = 0; i < 200; i++) {
            int size = random.nextInt(20);
            int limit = random.nextInt(25);
            List<Object> items = new ArrayList<>();
            for (int j = 0; j < size; j++) {
                items.add(Map.of("score", random.nextInt(10)));
            }
            com.ruleengine.model.PreFilter config = config("score", com.ruleengine.model.PreFilter.SortDirection.ASC,
                    com.ruleengine.model.PreFilter.Selection.FIRST, limit);

            Map<String, Object> filtered = PreFilter.apply(Map.of("items", items), config);
            List<?> selected = (List<?>) filtered.get("items");
            assertEquals(Math.min(limit, size), selected.size());
        }
    }

    // @ac:PRE-FILTER:REQ-002
    // @ac:PRE-FILTER:REQ-003
    @Test
    void comparesStringAndMixedValuesDeterministically() {
        com.ruleengine.model.PreFilter stringConfig = config("label",
                com.ruleengine.model.PreFilter.SortDirection.ASC,
                com.ruleengine.model.PreFilter.Selection.FIRST, 2);
        Map<String, Object> stringFiltered = PreFilter.apply(Map.of("items", List.of(
                Map.of("id", "b", "label", "beta"),
                Map.of("id", "a", "label", "alpha"))), stringConfig);
        List<?> stringSelected = (List<?>) stringFiltered.get("items");
        assertEquals("a", ((Map<?, ?>) stringSelected.get(0)).get("id"));

        com.ruleengine.model.PreFilter mixedConfig = config("label",
                com.ruleengine.model.PreFilter.SortDirection.ASC,
                com.ruleengine.model.PreFilter.Selection.FIRST, 2);
        Map<String, Object> mixedFiltered = PreFilter.apply(Map.of("items", List.of(
                Map.of("id", "mixed", "label", true),
                Map.of("id", "text", "label", "alpha"))), mixedConfig);
        List<?> mixedSelected = (List<?>) mixedFiltered.get("items");
        assertEquals(2, mixedSelected.size());
        assertEquals("text", ((Map<?, ?>) mixedSelected.get(0)).get("id"));
        assertEquals("mixed", ((Map<?, ?>) mixedSelected.get(1)).get("id"));
    }

    // @ac:PRE-FILTER:REQ-003
    @Test
    void seededMissingAndTiePropertyKeepsStableDeterministicOrder() {
        Random random = new Random(7331L);
        for (int i = 0; i < 200; i++) {
            boolean missingFirst = random.nextBoolean();
            boolean missingSecond = random.nextBoolean();
            int value = random.nextInt(5);
            Map<String, Object> first = missingFirst
                    ? Map.of("id", "first")
                    : Map.of("id", "first", "nested", Map.of("score", value));
            Map<String, Object> second = missingSecond
                    ? Map.of("id", "second")
                    : Map.of("id", "second", "nested", Map.of("score", value));

            com.ruleengine.model.PreFilter config = config("nested.score",
                    com.ruleengine.model.PreFilter.SortDirection.ASC,
                    com.ruleengine.model.PreFilter.Selection.FIRST, 2);
            Map<String, Object> filtered = PreFilter.apply(
                    Map.of("items", List.of(first, second)), config);
            List<?> selected = (List<?>) filtered.get("items");

            if (missingFirst && !missingSecond) {
                assertEquals("second", ((Map<?, ?>) selected.get(0)).get("id"));
            } else if (!missingFirst && missingSecond) {
                assertEquals("first", ((Map<?, ?>) selected.get(0)).get("id"));
            } else {
                assertEquals(2, selected.size());
            }
        }
    }

    // @ac:PRE-FILTER:REQ-004
    @Test
    void seededNegativeLimitPropertyIsAlwaysRejected() {
        Random random = new Random(4242L);
        for (int i = 0; i < 200; i++) {
            int limit = -1 - random.nextInt(10000);
            com.ruleengine.model.PreFilter config = config("score",
                    com.ruleengine.model.PreFilter.SortDirection.ASC,
                    com.ruleengine.model.PreFilter.Selection.FIRST, limit);
            assertThrows(RuleValidationException.class,
                    () -> PreFilter.apply(Map.of("items", List.of(Map.of("score", 1))), config));
        }
    }

    // @ac:PRE-FILTER:REQ-001
    @Test
    void nestedAttributeAndRequestPreFilterValuesRemainExact() {
        com.ruleengine.model.PreFilter config = config("nested.score",
                com.ruleengine.model.PreFilter.SortDirection.DESC,
                com.ruleengine.model.PreFilter.Selection.LAST, 1);

        com.ruleengine.model.EvaluationRequest request =
                new com.ruleengine.model.EvaluationRequest();
        request.setPreFilter(config);
        assertSame(config, request.getPreFilter());

        assertEquals("nested.score", config.getSortAttribute());
        assertEquals(com.ruleengine.model.PreFilter.SortDirection.DESC, config.getSortDirection());
        assertEquals(com.ruleengine.model.PreFilter.Selection.LAST, config.getSelection());
        assertEquals(1, config.getLimit());

        Map<String, Object> filtered = PreFilter.apply(Map.of("items", List.of(
                Map.of("nested", Map.of("score", 1)),
                Map.of("nested", Map.of("score", 4)))), config);
        List<?> selected = (List<?>) filtered.get("items");
        assertEquals(1, selected.size());
        assertEquals(1, ((Map<?, ?>) ((Map<?, ?>) selected.get(0)).get("nested")).get("score"));
    }

    private static com.ruleengine.model.PreFilter config(String sortAttribute,
                                          com.ruleengine.model.PreFilter.SortDirection direction,
                                          com.ruleengine.model.PreFilter.Selection selection,
                                          int limit) {
        com.ruleengine.model.PreFilter config = new com.ruleengine.model.PreFilter();
        config.setSortAttribute(sortAttribute);
        config.setSortDirection(direction);
        config.setSelection(selection);
        config.setLimit(limit);
        return config;
    }
}
