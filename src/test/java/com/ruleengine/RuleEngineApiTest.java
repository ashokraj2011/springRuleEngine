package com.ruleengine;

import com.ruleengine.engine.RuleEvaluator;
import com.ruleengine.engine.RuleValidator;
import com.ruleengine.model.ComparisonOperator;
import com.ruleengine.model.ConditionNode;
import com.ruleengine.model.EvaluationResponse;
import com.ruleengine.model.GroupEvaluationRequest;
import com.ruleengine.model.GroupEvaluationResponse;
import com.ruleengine.model.RuleDefinition;
import com.ruleengine.service.InMemoryRuleRepository;
import com.ruleengine.service.RuleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RuleEngineApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    RuleEvaluator evaluator;

    @Autowired
    RuleService service;

    @Autowired
    InMemoryRuleRepository repository;

    @Autowired
    RuleValidator validator;

    private String eval(String json) throws Exception {
        return mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(json))
                .andReturn().getResponse().getContentAsString();
    }

    private RuleDefinition accountRule() {
        RuleDefinition rule = new RuleDefinition();
        rule.setName("active-account");
        rule.setCondition(ConditionNode.all(List.of(
                ConditionNode.leaf("balance", ComparisonOperator.GREATER_THAN, 100),
                ConditionNode.leaf("status", ComparisonOperator.EQUALS, "active")
        )));
        return rule;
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

    // @ac:EVALUATION-GROUPS-5:AC-001
    @Test
    void groupEvaluationReturnsMatchesInInputOrder() throws Exception {
        String body = """
            {"rule":{"name":"active-account","condition":{"logic":"ALL","conditions":[
               {"field":"balance","operator":"GT","value":100},
               {"field":"status","operator":"EQUALS","value":"active"}]}},
             "rows":[
               {"balance":101,"status":"active"},
               {"balance":100,"status":"active"},
               {"balance":101,"status":"inactive"}]}
            """;

        mvc.perform(post("/api/evaluate/group").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results[0]").value(true))
                .andExpect(jsonPath("$.results[1]").value(false))
                .andExpect(jsonPath("$.results[2]").value(false));
    }

    // @ac:EVALUATION-GROUPS-5:AC-001
    @Test
    void groupEvaluationAcceptsEmptyRows() throws Exception {
        String body = """
            {"rule":{"name":"active-account","condition":{"logic":"ALL","conditions":[
               {"field":"balance","operator":"GT","value":100},
               {"field":"status","operator":"EQUALS","value":"active"}]}},
             "rows":[]}
            """;

        mvc.perform(post("/api/evaluate/group").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"results\":[]}"));
    }

    // @ac:EVALUATION-GROUPS-5:AC-001
    @Test
    void groupEvaluationRejectsInvalidRuleEvenWithEmptyRows() throws Exception {
        String body = """
            {"rule":{"name":"invalid","condition":{"field":"balance","operator":"BETWEEN","value":5}},
             "rows":[]}
            """;

        mvc.perform(post("/api/evaluate/group").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    // @ac:EVALUATION-GROUPS-5:REQ-001
    @Test
    void seededRowsMatchTheAccountPredicate() {
        Random random = new Random(1337L);
        RuleDefinition rule = accountRule();
        String[] statuses = {"active", "inactive", "closed", "ACTIVE"};

        for (int i = 0; i < 200; i++) {
            int balance = switch (i) {
                case 0 -> 100;
                case 1 -> 101;
                case 2 -> 99;
                default -> random.nextInt(401) - 100;
            };
            String accountStatus = switch (i) {
                case 0, 1, 2 -> "active";
                default -> statuses[random.nextInt(statuses.length)];
            };
            Map<String, Object> row = Map.of("balance", balance, "status", accountStatus);
            EvaluationResponse response = evaluator.evaluate(rule, row, false);

            assertEquals(balance > 100 && "active".equals(accountStatus), response.matched(),
                    "input " + i + ": " + row);
        }
    }

    // @ac:EVALUATION-GROUPS-5:REQ-002
    @Test
    void seededRowCollectionsPreserveResultCardinalityAndOrder() {
        Random random = new Random(4242L);
        RuleDefinition rule = accountRule();

        for (int i = 0; i < 200; i++) {
            int rowCount = switch (i) {
                case 0 -> 0;
                case 1 -> 1;
                case 2 -> 3;
                default -> random.nextInt(9);
            };
            List<Map<String, Object>> rows = new ArrayList<>();
            List<Boolean> expected = new ArrayList<>();
            for (int j = 0; j < rowCount; j++) {
                int balance = i == 2
                        ? switch (j) {
                            case 0 -> 101;
                            case 1 -> 100;
                            default -> 101;
                        }
                        : random.nextInt(401) - 100;
                String accountStatus = i == 2
                        ? (j == 2 ? "inactive" : "active")
                        : (random.nextBoolean() ? "active" : "inactive");
                Map<String, Object> row = Map.of("balance", balance, "status", accountStatus);
                rows.add(row);
                expected.add(evaluator.evaluate(rule, row, false).matched());
            }

            GroupEvaluationRequest request = new GroupEvaluationRequest();
            request.setRule(rule);
            request.setRows(rows);
            GroupEvaluationResponse response = service.evaluateGroup(request);

            assertEquals(expected, response.results(), "input collection " + i);
        }
    }

    // @ac:EVALUATION-GROUPS-5:REQ-002
    @Test
    void groupEvaluationDoesNotRequestTraces() {
        TraceRecordingRuleEvaluator groupEvaluator = new TraceRecordingRuleEvaluator(evaluator);
        RuleDefinition rule = accountRule();
        Map<String, Object> matchingRow = Map.of("balance", 101, "status", "active");
        Map<String, Object> nonMatchingRow = Map.of("balance", 100, "status", "active");

        RuleService groupService = new RuleService(repository, groupEvaluator, validator);
        GroupEvaluationRequest request = new GroupEvaluationRequest();
        request.setRule(rule);
        request.setRows(List.of(matchingRow, nonMatchingRow));

        assertEquals(List.of(true, false), groupService.evaluateGroup(request).results());
        assertEquals(List.of(false, false), groupEvaluator.traceFlags);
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

    private static class TraceRecordingRuleEvaluator extends RuleEvaluator {
        private final RuleEvaluator delegate;
        private final List<Boolean> traceFlags = new ArrayList<>();

        private TraceRecordingRuleEvaluator(RuleEvaluator delegate) {
            super(null, null, null, null);
            this.delegate = delegate;
        }

        @Override
        public EvaluationResponse evaluate(RuleDefinition rule, Map<String, Object> data, boolean includeTrace) {
            traceFlags.add(includeTrace);
            return delegate.evaluate(rule, data, false);
        }
    }
}
