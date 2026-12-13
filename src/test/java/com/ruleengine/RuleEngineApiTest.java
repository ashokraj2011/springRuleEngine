package com.ruleengine;

import com.ruleengine.engine.RuleEvaluator;
import com.ruleengine.model.ComparisonOperator;
import com.ruleengine.model.ConditionNode;
import com.ruleengine.model.EvaluationResponse;
import com.ruleengine.model.RuleDefinition;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RuleEngineApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    RuleEvaluator evaluator;

    private String eval(String json) throws Exception {
        return mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(json))
                .andReturn().getResponse().getContentAsString();
    }

    @Test
    void matchesNestedRuleAndResolvesOutput() throws Exception {
        String body = """
            {"rule":{"name":"adult-vip","condition":{"logic":"ALL","conditions":[
               {"field":"customer.age","operator":"GTE","value":18},
               {"field":"customer.tier","operator":"IN","value":["gold","platinum"]},
               {"logic":"NOT","condition":{"field":"customer.blocked","operator":"EQUALS","value":true}}]},
              "onMatch":{"message":"Hi ${customer.name}","discount":10}},
             "data":{"customer":{"name":"Asha","age":30,"tier":"gold","blocked":false}}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matched").value(true))
                .andExpect(jsonPath("$.output.message").value("Hi Asha"))
                .andExpect(jsonPath("$.output.discount").value(10));
    }

    @Test
    void doesNotMatchWhenConditionFails() throws Exception {
        String body = """
            {"rule":{"name":"r","condition":{"field":"amount","operator":"BETWEEN","value":[10,20]},
              "onNoMatch":{"result":"rejected"}},"data":{"amount":99}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matched").value(false))
                .andExpect(jsonPath("$.output.result").value("rejected"));
    }

    @Test
    void wildcardPathAndAliasOperators() throws Exception {
        String body = """
            {"rule":{"name":"r","condition":{"field":"order.items[*].sku","operator":"contains","value":"B2"}},
             "data":{"order":{"items":[{"sku":"A1"},{"sku":"B2"}]}}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(jsonPath("$.matched").value(true));
    }

    @Test
    void invalidRuleReturns400() throws Exception {
        String body = """
            {"rule":{"name":"bad","condition":{"field":"x","operator":"BETWEEN","value":5}},"data":{}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void storedRuleLifecycle() throws Exception {
        String rule = """
            {"id":"r1","name":"stored","condition":{"field":"x","operator":"GT","value":1},"onMatch":{"ok":true}}
            """;
        mvc.perform(post("/api/rules").contentType(MediaType.APPLICATION_JSON).content(rule))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/rules/r1/evaluate").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\":{\"x\":5}}"))
                .andExpect(jsonPath("$.matched").value(true));
        mvc.perform(post("/api/rules/nope/evaluate").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\":{}}"))
                .andExpect(status().isNotFound());
    }

    // @ac:EVAL-CCRE:AC-001
    // @ac:EVAL-CCRE:REQ-001
    // @ac:EVAL-CCRE:REQ-002
    // @ac:EVAL-CCRE:REQ-003
    @Test
    void evaluatesEachRowIndependentlyAndPreservesInputOrder() throws Exception {
        String body = """
            {
              "rule": {
                "name": "active-high-balance",
                "condition": {
                  "logic": "ALL",
                  "conditions": [
                    {"field": "balance", "operator": "GT", "value": 100},
                    {"field": "status", "operator": "EQUALS", "value": "active"}
                  ]
                },
                "onMatch": {"accountId": "${accountId}"},
                "onNoMatch": {"accountId": "${accountId}"}
              },
              "rows": [
                {"accountId": "a-0", "balance": 150, "status": "active"},
                {"accountId": "a-1", "balance": 150, "status": "inactive"},
                {"accountId": "a-2", "balance": 50, "status": "active"},
                {"accountId": "a-3", "balance": 125, "status": "active"}
              ]
            }
            """;

        mvc.perform(post("/api/evaluate/rows").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results.length()").value(4))
                .andExpect(jsonPath("$.results[0].matched").value(true))
                .andExpect(jsonPath("$.results[1].matched").value(false))
                .andExpect(jsonPath("$.results[2].matched").value(false))
                .andExpect(jsonPath("$.results[3].matched").value(true))
                .andExpect(jsonPath("$.results[0].trace").exists())
                .andExpect(jsonPath("$.results[0].output.accountId").value("a-0"))
                .andExpect(jsonPath("$.results[1].output.accountId").value("a-1"))
                .andExpect(jsonPath("$.results[2].output.accountId").value("a-2"))
                .andExpect(jsonPath("$.results[3].output.accountId").value("a-3"));
    }

    // @ac:EVAL-CCRE:REQ-001
    @Test
    void rowResultsMatchIndependentEvaluationsForSeededInputs() {
        Random random = new Random(1337L);
        RuleDefinition rule = activeBalanceRule();
        List<Map<String, Object>> rows = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            rows.add(row("p1-" + i, random.nextInt(2_001) - 1_000,
                    random.nextBoolean() ? "active" : "inactive"));
        }

        List<EvaluationResponse> results = evaluator.evaluateRows(rule, rows, false);
        for (int i = 0; i < rows.size(); i++) {
            assertEquals(evaluator.evaluate(rule, rows.get(i), false).matched(), results.get(i).matched());
            assertEquals(rows.get(i).get("accountId"), results.get(i).output().get("accountId"));
        }

        List<Map<String, Object>> reversedRows = new ArrayList<>(rows);
        Collections.reverse(reversedRows);
        List<EvaluationResponse> reversedResults = evaluator.evaluateRows(rule, reversedRows, false);
        for (int i = 0; i < rows.size(); i++) {
            assertEquals(results.get(rows.size() - i - 1).matched(), reversedResults.get(i).matched());
            assertEquals(reversedRows.get(i).get("accountId"), reversedResults.get(i).output().get("accountId"));
        }
    }

    // @ac:EVAL-CCRE:REQ-002
    @Test
    void rowResultsPreserveCardinalityAndPositionForSeededInputs() {
        Random random = new Random(1338L);
        RuleDefinition rule = activeBalanceRule();
        for (int iteration = 0; iteration < 200; iteration++) {
            int rowCount = random.nextInt(21);
            List<Map<String, Object>> rows = new ArrayList<>();
            for (int i = 0; i < rowCount; i++) {
                rows.add(row("p2-" + iteration + "-" + i, random.nextInt(2_001) - 1_000,
                        random.nextBoolean() ? "active" : "inactive"));
            }

            List<EvaluationResponse> results = evaluator.evaluateRows(rule, rows, false);
            assertEquals(rowCount, results.size());
            for (int i = 0; i < rowCount; i++) {
                assertEquals(rows.get(i).get("accountId"), results.get(i).output().get("accountId"));
            }
        }
    }

    // @ac:EVAL-CCRE:REQ-003
    @Test
    void exampleGrammarMatchesOnlyRowsSatisfyingBothPredicatesForSeededInputs() {
        Random random = new Random(1339L);
        RuleDefinition rule = activeBalanceRule();
        List<Map<String, Object>> rows = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            rows.add(row("p3-" + i, random.nextInt(2_001) - 1_000,
                    random.nextBoolean() ? "active" : "inactive"));
        }

        List<EvaluationResponse> results = evaluator.evaluateRows(rule, rows, false);
        for (int i = 0; i < rows.size(); i++) {
            boolean expected = (int) rows.get(i).get("balance") > 100
                    && "active".equals(rows.get(i).get("status"));
            assertEquals(expected, results.get(i).matched());
        }
    }

    private RuleDefinition activeBalanceRule() {
        RuleDefinition rule = new RuleDefinition();
        rule.setName("active-high-balance");
        rule.setCondition(ConditionNode.all(List.of(
                ConditionNode.leaf("balance", ComparisonOperator.GREATER_THAN, 100),
                ConditionNode.leaf("status", ComparisonOperator.EQUALS, "active")
        )));
        rule.setOnMatch(Map.of("accountId", "${accountId}"));
        rule.setOnNoMatch(Map.of("accountId", "${accountId}"));
        return rule;
    }

    private Map<String, Object> row(String accountId, int balance, String status) {
        return Map.of("accountId", accountId, "balance", balance, "status", status);
    }
}
