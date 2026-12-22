package com.ruleengine;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruleengine.engine.RuleEvaluator;
import com.ruleengine.engine.RuleValidationException;
import com.ruleengine.model.EvaluationResponse;
import com.ruleengine.model.RuleDefinition;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class RuleEvaluatorEvaluationGroupTest {

    @Autowired
    private RuleEvaluator evaluator;

    @Autowired
    private ObjectMapper objectMapper;

    // @ac:YXZ:AC-001
    // @clause:YXZ:REQ-001 Verify each rule group uses only its own keyed row.
    @Test
    void evaluatesMatchingAndNonMatchingGroupsIndependently() throws Exception {
        RuleDefinition rule = rule("""
                {"name":"account-rule","condition":{"logic":"ALL","conditions":[
                  {"field":{"name":"account_type","namespace":"accounts","datasource":"CASGraphQL","evaluation_group":"1"},"operator":"EQUALS","value":"BROKERAGE"},
                  {"field":{"name":"balances.total","namespace":"accounts","datasource":"CASGraphQL","evaluation_group":"1"},"operator":"GT","value":10000},
                  {"field":{"name":"status","namespace":"accounts","datasource":"CASGraphQL","evaluation_group":"1"},"operator":"EQUALS","value":"ACTIVE"}
                ]}}
                """);
        Map<String, Object> data = data("""
                {"accounts":[
                  {"metadata":{"primaryKey":"customer-1/account-1"},"account_type":"BROKERAGE","balances":{"total":25000},"status":"ACTIVE"},
                  {"metadata":{"primaryKey":"customer-2/account-2"},"account_type":"BROKERAGE","balances":{"total":10000},"status":"ACTIVE"}
                ]}
                """);

        List<EvaluationResponse> results = evaluator.evaluateGrouped(rule, data, false);

        assertEquals(2, results.size());
        assertTrue(results.get(0).matched());
        assertFalse(results.get(1).matched());
    }

    // @ac:YXZ:AC-001
    // @clause:YXZ:REQ-002 Parse structured field metadata and nested paths.
    @Test
    void supportsNestedFieldsAndLegacyFieldStrings() throws Exception {
        RuleDefinition structuredRule = rule("""
                {"name":"nested","condition":{"field":{"name":"balances.total","namespace":"accounts","evaluation_group":"1"},"operator":"GT","value":10000}}
                """);
        RuleDefinition legacyRule = rule("""
                {"name":"legacy","condition":{"field":"amount","operator":"GT","value":10000}}
                """);

        assertTrue(evaluator.evaluateGrouped(structuredRule, data("""
                {"accounts":[{"metadata":{"primaryKey":"one"},"balances":{"total":10001}}]}
                """), false).get(0).matched());
        assertTrue(evaluator.evaluate(legacyRule, data("{\"amount\":10001}"), false).matched());
    }

    // @ac:YXZ:AC-001
    // @clause:YXZ:REQ-004 Reject absent and duplicate primary keys explicitly.
    @Test
    void rejectsMissingAndDuplicatePrimaryKeys() throws Exception {
        RuleDefinition rule = rule("""
                {"name":"keyed","condition":{"field":{"name":"amount","namespace":"accounts","evaluation_group":"1"},"operator":"GT","value":0}}
                """);

        assertThrows(RuleValidationException.class, () -> evaluator.evaluateGrouped(rule, data("""
                {"accounts":[{"amount":1}]}
                """), false));
        assertThrows(RuleValidationException.class, () -> evaluator.evaluateGrouped(rule, data("""
                {"accounts":[
                  {"metadata":{"primaryKey":"same"},"amount":1},
                  {"metadata":{"primaryKey":"same"},"amount":2}
                ]}
                """), false));
    }

    // @ac:YXZ:AC-001
    // @clause:YXZ:REQ-005 Preserve the strict greater-than boundary.
    @Test
    void preservesExactGreaterThanBoundary() throws Exception {
        RuleDefinition rule = rule("""
                {"name":"threshold","condition":{"field":{"name":"balance","namespace":"accounts","evaluation_group":"1"},"operator":"GT","value":10000}}
                """);

        assertFalse(evaluator.evaluateGrouped(rule, data("""
                {"accounts":[{"metadata":{"primaryKey":"equal"},"balance":10000}]}
                """), false).get(0).matched());
        assertTrue(evaluator.evaluateGrouped(rule, data("""
                {"accounts":[{"metadata":{"primaryKey":"above"},"balance":10001}]}
                """), false).get(0).matched());
    }

    // @ac:YXZ:REQ-001
    @Test
    void p1GroupIsolationAcrossSeededInputs() {
        Random random = new Random(1337);
        for (int i = 0; i < 200; i++) {
            int threshold = random.nextInt(20_001) - 10_000;
            RuleDefinition rule = ruleUnchecked("""
                    {"name":"isolation","condition":{"field":{"name":"value","namespace":"accounts","evaluation_group":"1"},"operator":"GT","value":%d}}
                    """.formatted(threshold));
            Map<String, Object> data = keyedRows(
                    Map.of("value", threshold + 1),
                    Map.of("value", threshold - 1)
            );

            List<EvaluationResponse> results = evaluator.evaluateGrouped(rule, data, false);

            assertEquals(2, results.size());
            assertTrue(results.get(0).matched());
            assertFalse(results.get(1).matched());
        }
    }

    // @ac:YXZ:REQ-003
    @Test
    void p2ResultCardinalityMatchesDistinctKeys() {
        Random random = new Random(1338);
        for (int i = 0; i < 200; i++) {
            int count = 1 + random.nextInt(8);
            RuleDefinition rule = ruleUnchecked("""
                    {"name":"cardinality","condition":{"field":{"name":"value","namespace":"accounts","evaluation_group":"1"},"operator":"EXISTS"}}
                    """);
            List<Map<String, Object>> rows = new ArrayList<>();
            for (int row = 0; row < count; row++) {
                rows.add(Map.of("metadata", Map.of("primaryKey", "key-" + row), "value", row));
            }

            assertEquals(count, evaluator.evaluateGrouped(rule, Map.of("accounts", rows), false).size());
        }
    }

    // @ac:YXZ:REQ-004
    @Test
    void p3InvalidKeysAreAlwaysRejected() {
        Random random = new Random(1339);
        for (int i = 0; i < 200; i++) {
            RuleDefinition rule = ruleUnchecked("""
                    {"name":"invalid-key","condition":{"field":{"name":"value","namespace":"accounts","evaluation_group":"1"},"operator":"EXISTS"}}
                    """);
            Map<String, Object> row = new LinkedHashMap<>();
            if (random.nextBoolean()) {
                row.put("metadata", Map.of("primaryKey", "duplicate"));
            }
            List<Map<String, Object>> rows = List.of(row,
                    Map.of("metadata", Map.of("primaryKey", "duplicate"), "value", 1));

            assertThrows(RuleValidationException.class,
                    () -> evaluator.evaluateGrouped(rule, Map.of("accounts", rows), false));
        }
    }

    // @ac:YXZ:REQ-005
    @Test
    void p4StrictGreaterThanHoldsAroundThreshold() {
        Random random = new Random(1340);
        for (int i = 0; i < 200; i++) {
            int value = 9_999 + random.nextInt(3);
            RuleDefinition rule = ruleUnchecked("""
                    {"name":"boundary","condition":{"field":{"name":"balance","namespace":"accounts","evaluation_group":"1"},"operator":"GT","value":10000}}
                    """);

            boolean matched = evaluator.evaluateGrouped(rule, keyedRows(
                    Map.of("balance", value)
            ), false).get(0).matched();

            assertEquals(value > 10000, matched);
        }
    }

    private RuleDefinition rule(String json) throws Exception {
        return objectMapper.readValue(json, RuleDefinition.class);
    }

    private RuleDefinition ruleUnchecked(String json) {
        try {
            return rule(json);
        } catch (Exception exception) {
            throw new AssertionError(exception);
        }
    }

    private Map<String, Object> data(String json) throws Exception {
        return objectMapper.readValue(json, new TypeReference<>() {
        });
    }

    private Map<String, Object> keyedRows(Map<String, Object>... values) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (int i = 0; i < values.length; i++) {
            Map<String, Object> row = new LinkedHashMap<>(values[i]);
            row.put("metadata", Map.of("primaryKey", "key-" + i));
            rows.add(row);
        }
        return Map.of("accounts", rows);
    }
}
