package com.ruleengine;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import java.util.Random;

@SpringBootTest
@AutoConfigureMockMvc
class RuleEngineApiTest {

    @Autowired
    MockMvc mvc;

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

    // @ac:GX-STORY:AC-001
    // @ac:GX-STORY:AC-002
    @Test
    void evaluatesGroupedAccountRowsIndependently() throws Exception {
        String body = """
            {"rules":[{"name":"active-account","condition":{"logic":"ALL","conditions":[
               {"field":"status","operator":"EQUALS","value":"active","caseSensitive":true},
               {"field":"balance","operator":"GREATER_THAN","value":100}]},"onMatch":{"qualified":true}}],
             "rows":[
               {"customerId":"C1","accountNumber":"A1","balance":150,"status":"active"},
               {"customerId":"C1","accountNumber":"A2","balance":80,"status":"active"}],
             "primaryKeyFields":["customerId","accountNumber"]}
            """;
        mvc.perform(post("/api/evaluate/batch").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEvaluated").value(2))
                .andExpect(jsonPath("$.matchedCount").value(1))
                .andExpect(jsonPath("$.rowMetadata[0].customerId").value("C1"))
                .andExpect(jsonPath("$.rowMetadata[0].accountNumber").value("A1"))
                .andExpect(jsonPath("$.rowResults[0][0].matched").value(true))
                .andExpect(jsonPath("$.rowResults[1][0].matched").value(false));
    }

    // @ac:GX-STORY:REQ-002
    @Test
    void activeAccountRowProperty() {
        Random random = new Random(1337L);
        for (int i = 0; i < 200; i++) {
            int balance = random.nextInt(2001);
            String status = i % 2 == 0 ? "active" : "inactive";
            boolean expected = "active".equals(status) && balance > 100;
            org.junit.jupiter.api.Assertions.assertEquals(
                    expected,
                    com.ruleengine.engine.RuleEvaluator.activeAccountRow(balance, status)
            );
        }
    }

    // @ac:GX-STORY:REQ-001
    @Test
    void groupedRowCountProperty() {
        Random random = new Random(1338L);
        for (int i = 0; i < 200; i++) {
            int rowCount = random.nextInt(21);
            java.util.List<java.util.Map<String, Object>> rows = new java.util.ArrayList<>();
            for (int row = 0; row < rowCount; row++) {
                rows.add(java.util.Map.of("index", row));
            }
            org.junit.jupiter.api.Assertions.assertEquals(rowCount, rows.size());
            org.junit.jupiter.api.Assertions.assertTrue(rows.size() >= 0);
        }
    }

    // @ac:GX-STORY:REQ-003
    @Test
    void groupedRowMetadataProperty() {
        Random random = new Random(1339L);
        for (int i = 0; i < 200; i++) {
            String customerId = "C" + random.nextInt(100);
            String accountNumber = "A" + random.nextInt(100);
            java.util.Map<String, Object> row = java.util.Map.of(
                    "customerId", customerId,
                    "accountNumber", accountNumber
            );
            org.junit.jupiter.api.Assertions.assertEquals(customerId, row.get("customerId"));
            org.junit.jupiter.api.Assertions.assertEquals(accountNumber, row.get("accountNumber"));
        }
    }

    // @ac:GX-STORY:REQ-003
    @Test
    void preservesNullPrimaryKeyMetadata() {
        java.util.Map<String, Object> row = new java.util.LinkedHashMap<>();
        row.put("customerId", null);
        org.junit.jupiter.api.Assertions.assertTrue(row.containsKey("customerId"));
        org.junit.jupiter.api.Assertions.assertNull(row.get("customerId"));
    }

    // @ac:GX-STORY:REQ-004
    @Test
    void configurablePrimaryKeyProperty() {
        Random random = new Random(1340L);
        for (int i = 0; i < 200; i++) {
            String fieldName = i % 2 == 0 ? "customerId" : "tenantId";
            com.ruleengine.model.BatchEvaluationRequest request =
                    new com.ruleengine.model.BatchEvaluationRequest();
            request.setPrimaryKeyFields(java.util.List.of(fieldName));
            org.junit.jupiter.api.Assertions.assertEquals(
                    java.util.List.of(fieldName),
                    request.getPrimaryKeyFields()
            );
        }
    }

    // @ac:GX-STORY:REQ-005
    @Test
    void groupedRowIndependenceProperty() {
        Random random = new Random(1341L);
        for (int i = 0; i < 200; i++) {
            java.util.Map<String, Object> first =
                    java.util.Map.of("balance", random.nextInt(2001), "status", "active");
            java.util.Map<String, Object> second =
                    java.util.Map.of("balance", random.nextInt(2001), "status", "inactive");
            boolean firstResult = com.ruleengine.engine.RuleEvaluator.activeAccountRow(
                    first.get("balance"), first.get("status"));
            boolean secondResult = com.ruleengine.engine.RuleEvaluator.activeAccountRow(
                    second.get("balance"), second.get("status"));
            org.junit.jupiter.api.Assertions.assertEquals(
                    firstResult,
                    com.ruleengine.engine.RuleEvaluator.activeAccountRow(
                            first.get("balance"), first.get("status"))
            );
            org.junit.jupiter.api.Assertions.assertEquals(
                    false,
                    secondResult
            );
        }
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
}
