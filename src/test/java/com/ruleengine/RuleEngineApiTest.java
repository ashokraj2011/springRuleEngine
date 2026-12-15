package com.ruleengine;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruleengine.engine.RuleEvaluator;
import com.ruleengine.engine.RuleValidationException;
import com.ruleengine.model.EvaluationResponse;
import com.ruleengine.model.RuleDefinition;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RuleEngineApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper objectMapper;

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

    // @ac:DEC-16:AC-001
    @Test
    void evaluatesOrderedAccountRows() throws Exception {
        String body = """
            {"rule":{"name":"active-high-balance","condition":{"logic":"ALL","conditions":[
               {"field":"balance","operator":"GT","value":100},
               {"field":"status","operator":"EQUALS","value":"active"}]}},
             "data":{"accounts":[
               {"accountId":"a1","balance":101,"status":"active"},
               {"accountId":"a2","balance":100,"status":"active"},
               {"accountId":"a3","balance":200,"status":"inactive"}]}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rowResults.length()").value(3))
                .andExpect(jsonPath("$.rowResults[0].row.accountId").value("a1"))
                .andExpect(jsonPath("$.rowResults[0].evaluation.matched").value(true))
                .andExpect(jsonPath("$.rowResults[1].evaluation.matched").value(false))
                .andExpect(jsonPath("$.rowResults[2].evaluation.matched").value(false));
    }

    // @ac:DEC-16:AC-001
    @Test
    void rejectsInvalidAccountRows() throws Exception {
        String body = """
            {"rule":{"name":"active-high-balance","condition":{"logic":"ALL","conditions":[
               {"field":"balance","operator":"GT","value":100},
               {"field":"status","operator":"EQUALS","value":"active"}]}},
             "data":{"accounts":[{"accountId":"a1","balance":null,"status":"active"}]}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    // @ac:DEC-16:AC-001
    @Test
    void returnsEmptyRowsForEmptyAccountCollection() throws Exception {
        String body = """
            {"rule":{"name":"active-high-balance","condition":{"logic":"ALL","conditions":[
               {"field":"balance","operator":"GT","value":100},
               {"field":"status","operator":"EQUALS","value":"active"}]}},
             "data":{"accounts":[]}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rowResults.length()").value(0));
    }

    // @ac:DEC-16:REQ-001
    @Test
    void seededRowsSatisfyBothPredicates() throws Exception {
        RuleDefinition rule = accountRule();
        Random random = new Random(1337L);
        for (int i = 0; i < 40; i++) {
            int balance = random.nextInt(401) - 100;
            String status = random.nextBoolean() ? "active" : "inactive";
            EvaluationResponse response = evaluateRows(rule, List.of(row(i, balance, status)));
            assertEquals(balance > 100 && "active".equals(status),
                    response.rowResults().get(0).evaluation().matched());
        }
    }

    // @ac:DEC-16:REQ-002
    @Test
    void seededRowsPreserveInputOrderAndCount() throws Exception {
        RuleDefinition rule = accountRule();
        Random random = new Random(1338L);
        for (int i = 0; i < 40; i++) {
            int count = random.nextInt(8);
            List<Map<String, Object>> rows = new ArrayList<>();
            for (int row = 0; row < count; row++) {
                rows.add(row(row, 101, "active"));
            }
            EvaluationResponse response = evaluateRows(rule, rows);
            assertEquals(count, response.rowResults().size());
            for (int row = 0; row < count; row++) {
                assertEquals("a" + row, response.rowResults().get(row).row().get("accountId"));
            }
        }
    }

    // @ac:DEC-16:REQ-003
    @Test
    void seededInvalidRowsAreRejected() throws Exception {
        RuleDefinition rule = accountRule();
        Random random = new Random(1339L);
        for (int i = 0; i < 40; i++) {
            Map<String, Object> invalid = new HashMap<>(row(i, 101, "active"));
            if (random.nextBoolean()) {
                invalid.put("balance", null);
            } else {
                invalid.put("balance", "not-a-number");
            }
            assertThrows(RuleValidationException.class, () -> evaluateRows(rule, List.of(invalid)));
        }
    }

    // @ac:DEC-16:REQ-004
    @Test
    void seededEmptyRowsRemainEmpty() throws Exception {
        RuleDefinition rule = accountRule();
        Random random = new Random(1340L);
        for (int i = 0; i < 40; i++) {
            assertTrue(evaluateRows(rule, List.of()).rowResults().isEmpty());
            random.nextInt();
        }
    }

    private EvaluationResponse evaluateRows(
            RuleDefinition rule,
            List<Map<String, Object>> rows
    ) {
        return evaluator.evaluate(rule, Map.of("accounts", rows), false);
    }

    private RuleDefinition accountRule() throws Exception {
        return objectMapper.readValue("""
            {"name":"active-high-balance","condition":{"logic":"ALL","conditions":[
               {"field":"balance","operator":"GT","value":100},
               {"field":"status","operator":"EQUALS","value":"active"}]}}
            """, RuleDefinition.class);
    }

    private Map<String, Object> row(int id, Object balance, String status) {
        Map<String, Object> row = new HashMap<>();
        row.put("accountId", "a" + id);
        row.put("balance", balance);
        row.put("status", status);
        return row;
    }
}
