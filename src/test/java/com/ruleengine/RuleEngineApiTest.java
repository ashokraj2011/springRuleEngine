package com.ruleengine;

import com.ruleengine.engine.GroupedRuleEvaluator;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RuleEngineApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    GroupedRuleEvaluator groupedRuleEvaluator;

    private String eval(String json) throws Exception {
        return mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(json))
                .andReturn().getResponse().getContentAsString();
    }

    // @ac:ASHOK-101:AC-001
    @Test
    void evaluatesEachAccountRowAndReportsTheStrictBoundary() throws Exception {
        String body = """
            {"rule":"account.balance > 100 AND account.status = 'active'",
             "data":{"account":[
               {"balance":101,"status":"active"},
               {"balance":100,"status":"active"},
               {"balance":150,"status":"inactive"}]}}
            """;

        mvc.perform(post("/api/evaluate/groups").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.namespace").value("account"))
                .andExpect(jsonPath("$.matches.length()").value(3))
                .andExpect(jsonPath("$.matches[0]").value(true))
                .andExpect(jsonPath("$.matches[1]").value(false))
                .andExpect(jsonPath("$.matches[2]").value(false));
    }

    // @ac:ASHOK-101:AC-002
    @Test
    void evaluatesNamespaceSpecificAttributes() throws Exception {
        String body = """
            {"rule":"invoice.total > 50 AND invoice.state = 'open'",
             "data":{"invoice":[
               {"total":75,"state":"open"},
               {"total":90,"state":"closed"}]}}
            """;

        mvc.perform(post("/api/evaluate/groups").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.namespace").value("invoice"))
                .andExpect(jsonPath("$.matches[0]").value(true))
                .andExpect(jsonPath("$.matches[1]").value(false));
    }

    // @ac:ASHOK-101:REQ-001
    @Test
    void selectsRowsUsingThePredicateNamespaceAndAllowsAnEmptyGroup() throws Exception {
        String body = """
            {"rule":"account.balance > 100",
             "data":{"account":[],"invoice":[{"total":200}]}}
            """;

        mvc.perform(post("/api/evaluate/groups").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.namespace").value("account"))
                .andExpect(jsonPath("$.matches.length()").value(0));
    }

    // @ac:ASHOK-101:REQ-002
    @Test
    void evaluatesGeneratedRowListsIndependentlyAndPreservesTheirOrder() {
        Random random = new Random(1337L);
        for (int iteration = 0; iteration < 200; iteration++) {
            int rowCount = random.nextInt(21);
            List<Map<String, Object>> rows = new ArrayList<>(rowCount);
            List<Boolean> expected = new ArrayList<>(rowCount);
            for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {
                int balance = random.nextInt(501) - 100;
                String status = random.nextBoolean() ? "active" : "inactive";
                Map<String, Object> row = new HashMap<>();
                row.put("balance", balance);
                row.put("status", status);
                rows.add(row);
                expected.add(balance > 100 && status.equals("active"));
            }

            var response = groupedRuleEvaluator.evaluate(
                    "account.balance > 100 AND account.status = 'active'",
                    Map.of("account", rows)
            );

            assertEquals("account", response.namespace());
            assertEquals(expected, response.matches(), "generated row list " + iteration);
        }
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
}
