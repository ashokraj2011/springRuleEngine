package com.ruleengine;

import com.ruleengine.engine.RuleEvaluator;
import com.ruleengine.model.ComparisonOperator;
import com.ruleengine.model.ConditionNode;
import com.ruleengine.model.GroupedEvaluationResponse;
import com.ruleengine.model.GroupedEvaluationRequest;
import com.ruleengine.model.RuleDefinition;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GroupedEvaluationApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    RuleEvaluator evaluator;

    // @ac:DEC-17-1:AC-001
    @Test
    void evaluatesAccountRowsAndPreservesKeyMetadata() throws Exception {
        String body = """
            {"rule":{"name":"active-balance","condition":{"logic":"ALL","conditions":[
              {"field":"balance","operator":"GT","value":100},
              {"field":"status","operator":"EQUALS","value":"active"}]}},
             "groupingKeys":["customerId","accountNumber"],
             "rows":[
               {"customerId":"c1","accountNumber":"a1","balance":150,"status":"active"},
               {"customerId":"c1","accountNumber":"a2","balance":101,"status":"active"},
               {"customerId":"c1","accountNumber":"a3","balance":100,"status":"active"},
               {"customerId":"c1","accountNumber":"a4","balance":200,"status":"inactive"}]}
            """;

        mvc.perform(post("/api/evaluate/grouped")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groupMatched").value(false))
                .andExpect(jsonPath("$.rows.length()").value(4))
                .andExpect(jsonPath("$.rows[0].matched").value(true))
                .andExpect(jsonPath("$.rows[1].matched").value(true))
                .andExpect(jsonPath("$.rows[2].matched").value(false))
                .andExpect(jsonPath("$.rows[3].matched").value(false))
                .andExpect(jsonPath("$.rows[0].keyMetadata.customerId").value("c1"))
                .andExpect(jsonPath("$.rows[0].keyMetadata.accountNumber").value("a1"));
    }

    // @ac:DEC-17-1:REQ-001
    @Test
    void propertyProducesOneOutcomePerInputRow() {
        RuleDefinition rule = new RuleDefinition();
        rule.setName("balance-threshold");
        rule.setCondition(ConditionNode.leaf("balance", ComparisonOperator.GREATER_THAN, 100));
        Random random = new Random(1337);
        for (int i = 0; i < 200; i++) {
            int rowCount = random.nextInt(3) + 1;
            List<Map<String, Object>> rows = new ArrayList<>();
            for (int row = 0; row < rowCount; row++) {
                int balance = random.nextInt(20_001) - 10_000;
                rows.add(Map.of("customerId", "c" + i, "accountNumber", "a" + row, "balance", balance));
            }
            GroupedEvaluationResponse response = evaluator.evaluateGrouped(
                    rule,
                    rows,
                    List.of("customerId", "accountNumber"),
                    false
            );
            assertEquals(rowCount, response.rows().size(), "input group " + i);
            for (int row = 0; row < rowCount; row++) {
                Map<String, Object> input = rows.get(row);
                int balance = (Integer) input.get("balance");
                assertEquals(balance > 100, response.rows().get(row).matched());
            }
        }
    }

    // @ac:DEC-17-1:REQ-002
    @Test
    void propertyGroupOutcomeAndMetadataMatchIndependentOracle() {
        RuleDefinition rule = new RuleDefinition();
        rule.setName("balance-threshold");
        rule.setCondition(ConditionNode.leaf("balance", ComparisonOperator.GREATER_THAN, 100));
        Random random = new Random(1338);
        for (int i = 0; i < 200; i++) {
            int rowCount = random.nextInt(3) + 1;
            List<Map<String, Object>> rows = new ArrayList<>();
            boolean expectedGroupMatched = true;
            for (int row = 0; row < rowCount; row++) {
                int balance = random.nextInt(20_001) - 10_000;
                expectedGroupMatched &= balance > 100;
                rows.add(Map.of("customerId", "c" + i, "accountNumber", "a" + row, "balance", balance));
            }
            GroupedEvaluationResponse response = evaluator.evaluateGrouped(
                    rule,
                    rows,
                    List.of("customerId", "accountNumber"),
                    false
            );
            assertEquals(expectedGroupMatched, response.groupMatched(), "input group " + i);
            assertEquals(rowCount, response.rows().size(), "input group " + i);
            for (int row = 0; row < rowCount; row++) {
                Map<String, Object> input = rows.get(row);
                assertEquals(input.get("customerId"), response.rows().get(row).keyMetadata().get("customerId"));
                assertEquals(input.get("accountNumber"), response.rows().get(row).keyMetadata().get("accountNumber"));
            }
        }

    }

    // @ac:DEC-17-1:AC-001
    @Test
    void propertyEvaluatesBalanceAndStatusGrammarForEveryRow() {
        RuleDefinition rule = new RuleDefinition();
        rule.setName("active-balance");
        rule.setCondition(ConditionNode.all(List.of(
                ConditionNode.leaf("balance", ComparisonOperator.GREATER_THAN, 100),
                ConditionNode.leaf("status", ComparisonOperator.EQUALS, "active")
        )));
        Random random = new Random(1339);
        for (int i = 0; i < 200; i++) {
            int balance = random.nextInt(20_001) - 10_000;
            String status = random.nextBoolean() ? "active" : "inactive";
            GroupedEvaluationResponse response = evaluator.evaluateGrouped(
                    rule,
                    List.of(Map.of("customerId", "c" + i, "accountNumber", "a" + i,
                            "balance", balance, "status", status)),
                    List.of("customerId", "accountNumber"),
                    false
            );
            assertEquals(balance > 100 && "active".equals(status), response.groupMatched(), "input " + i);
            assertEquals(1, response.rows().size(), "input " + i);
        }
    }

    // @ac:DEC-17-1:AC-001
    @Test
    void emptyGroupedInputHasNoPassingGroup() throws Exception {
        String body = """
            {"rule":{"name":"r","condition":{"field":"balance","operator":"GT","value":100}},
             "groupingKeys":["customerId"],"rows":[]}
            """;
        mvc.perform(post("/api/evaluate/grouped")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groupMatched").value(false))
                .andExpect(jsonPath("$.rows.length()").value(0));
    }

    // @ac:DEC-17-1:AC-002
    @Test
    void rejectsMissingNullDuplicateAndInvalidRuleFields() throws Exception {
        String missingKey = """
            {"rule":{"name":"r","condition":{"field":"balance","operator":"GT","value":100}},
             "groupingKeys":["customerId"],"rows":[{"balance":150}]}
            """;
        String nullKey = groupedBody("[{\"customerId\":null,\"balance\":150}]");
        String duplicateKey = groupedBody("[{\"customerId\":\"c1\",\"balance\":150},{\"customerId\":\"c1\",\"balance\":160}]");
        String invalidBalance = groupedBody("[{\"customerId\":\"c1\",\"balance\":\"not-a-number\"}]");
        String unknownField = """
            {"rule":{"name":"r","condition":{"field":"missing","operator":"GT","value":100}},
             "groupingKeys":["customerId"],"rows":[{"customerId":"c1","balance":150}]}
            """;

        for (String body : List.of(missingKey, nullKey, duplicateKey, invalidBalance, unknownField)) {
            mvc.perform(post("/api/evaluate/grouped")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors").isArray());
        }
    }

    // @ac:DEC-17-1:AC-002
    @Test
    void rejectsDuplicateGroupingKeyNames() throws Exception {
        String body = """
            {"rule":{"name":"r","condition":{"field":"balance","operator":"GT","value":100}},
             "groupingKeys":["customerId","customerId"],
             "rows":[{"customerId":"c1","balance":150}]}
            """;
        mvc.perform(post("/api/evaluate/grouped")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void preservesIncludeTraceRequestFlag() {
        GroupedEvaluationRequest request = new GroupedEvaluationRequest();
        request.setIncludeTrace(true);
        assertTrue(request.isIncludeTrace());
    }

    private String groupedBody(String rows) {
        return """
            {"rule":{"name":"r","condition":{"field":"balance","operator":"GT","value":100}},
             "groupingKeys":["customerId"],"rows":%s}
            """.formatted(rows);
    }
}
