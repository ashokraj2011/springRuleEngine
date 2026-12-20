package com.ruleengine;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.ruleengine.engine.RuleEvaluator;
import com.ruleengine.engine.RuleValidationException;
import com.ruleengine.model.ConditionNode;
import com.ruleengine.model.ComparisonOperator;
import com.ruleengine.model.EvaluationResponse;
import com.ruleengine.model.RuleDefinition;

import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;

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

    // @ac:EVALUATION-GROUPS-2:AC-001
    @Test
    void groupedEvaluationPreservesMetadataOrderAndGrammarResults() throws Exception {
        String body = """
            {"rule":{"name":"active-account","condition":{"logic":"ALL","conditions":[
               {"field":"balance","operator":"GT","value":100},
               {"field":"status","operator":"EQUALS","value":"active"}]}},
             "groupingKeys":["customerId","accountNumber"],
             "data":[
               {"customerId":"c1","accountNumber":"a1","balance":101,"status":"active"},
               {"customerId":"c2","accountNumber":"a2","balance":100,"status":"active"},
               {"customerId":"c3","accountNumber":"a3","balance":101,"status":"inactive"}]}
            """;

        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groupedResults.length()").value(3))
                .andExpect(jsonPath("$.groupedResults[0].metadata.customerId").value("c1"))
                .andExpect(jsonPath("$.groupedResults[0].matched").value(true))
                .andExpect(jsonPath("$.groupedResults[1].matched").value(false))
                .andExpect(jsonPath("$.groupedResults[2].matched").value(false));
    }

    // @ac:EVALUATION-GROUPS-2:REQ-003
    @Test
    void groupedEvaluationReturnsEmptyForEmptyArray() throws Exception {
        String body = """
            {"rule":{"name":"empty","condition":{"field":"balance","operator":"GT","value":100}},
             "groupingKeys":["customerId"],"data":[]}
            """;

        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groupedResults.length()").value(0));
    }

    // @ac:EVALUATION-GROUPS-2:REQ-003
    @Test
    void groupedEvaluationRejectsMissingKeyAndWrongType() throws Exception {
        String body = """
            {"rule":{"name":"invalid","condition":{"field":"balance","operator":"GT","value":100}},
             "groupingKeys":["customerId"],"data":[{"balance":"100"}]}
            """;

        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid rule definition"));
    }

    // @ac:EVALUATION-GROUPS-2:REQ-003
    @Test
    void groupedEvaluationRejectsWrongTypeWhenGroupingKeyIsPresent() throws Exception {
        String body = """
            {"rule":{"name":"invalid-type","condition":{"field":"balance","operator":"GT","value":100}},
             "groupingKeys":["customerId"],"data":[{"customerId":"c1","balance":"100"}]}
            """;

        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid rule definition"));
    }

    // @ac:EVALUATION-GROUPS-2:REQ-001
    @Test
    void groupedEvaluationPropertyChecksUseSeededInputs() {
        RuleDefinition rule = groupedRule();
        Random random = new Random(1337);
        for (int i = 0; i < 200; i++) {
            int balance = random.nextInt(201);
            EvaluationResponse response = evaluator.evaluateGrouped(
                    rule,
                    List.of(Map.of("customerId", "c" + i, "balance", balance, "status", "active")),
                    List.of("customerId")
            );
            assertEquals(balance > 100, response.groupedResults().get(0).matched());
        }
    }

    // @ac:EVALUATION-GROUPS-2:REQ-002
    @Test
    void groupedEvaluationPropertyChecksStableOrder() {
        RuleDefinition rule = groupedRule();
        Random random = new Random(1338);
        for (int i = 0; i < 200; i++) {
            int balance = random.nextInt(201);
            Map<String, Object> row = Map.of("customerId", "c" + i, "balance", balance, "status", "active");
            EvaluationResponse first = evaluator.evaluateGrouped(rule, List.of(row), List.of("customerId"));
            EvaluationResponse second = evaluator.evaluateGrouped(rule, List.of(row), List.of("customerId"));
            assertEquals(first.groupedResults(), second.groupedResults());
        }
    }

    // @ac:EVALUATION-GROUPS-2:REQ-003
    @Test
    void groupedEvaluationPropertyChecksInvalidInputRejectionShape() {
        RuleDefinition rule = groupedRule();
        Random random = new Random(1339);
        for (int i = 0; i < 200; i++) {
            Map<String, Object> row = Map.of("customerId", "c" + random.nextInt(), "balance", "wrong");
            assertThrows(RuleValidationException.class,
                    () -> evaluator.evaluateGrouped(rule, List.of(row), List.of("customerId")));
        }
    }

    private RuleDefinition groupedRule() {
        RuleDefinition rule = new RuleDefinition();
        rule.setName("property-rule");
        rule.setCondition(ConditionNode.all(List.of(
                ConditionNode.leaf("balance", ComparisonOperator.GREATER_THAN, 100),
                ConditionNode.leaf("status", ComparisonOperator.EQUALS, "active")
        )));
        return rule;
    }
}
