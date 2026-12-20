package com.ruleengine;

import com.ruleengine.model.ConditionNode;
import com.ruleengine.model.ComparisonOperator;
import com.ruleengine.model.EvaluationGroupRequest;
import com.ruleengine.model.EvaluationGroupRow;
import com.ruleengine.model.LogicalOperator;
import com.ruleengine.model.RuleDefinition;
import com.ruleengine.service.RuleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GroupEvaluationApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    RuleService service;

    // @ac:DEC-20-1:AC-001
    @Test
    void evaluatesEachRowAndReturnsBooleanOutcomes() throws Exception {
        String body = """
                {
                  "namespace": "Account",
                  "rule": {
                    "name": "active-high-balance",
                    "condition": {
                      "logic": "ALL",
                      "conditions": [
                        {"field": "balance", "operator": "GREATER_THAN", "value": 100},
                        {"field": "status", "operator": "EQUALS", "value": "active"}
                      ]
                    }
                  },
                  "rows": [
                    {"metadata": {"customerId": "C1", "accountNumber": "A1"},
                     "attributes": {"balance": 100, "status": "active"}},
                    {"metadata": {"customerId": "C1", "accountNumber": "A2"},
                     "attributes": {"balance": 101, "status": "active"}},
                    {"metadata": {"customerId": "C2", "accountNumber": "A3"},
                     "attributes": {"balance": 101, "status": "inactive"}}
                  ]
                }
                """;

        mvc.perform(post("/api/evaluate/group")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results.length()").value(3))
                .andExpect(jsonPath("$.results[0].matched").value(false))
                .andExpect(jsonPath("$.results[1].matched").value(true))
                .andExpect(jsonPath("$.results[2].matched").value(false));
    }

    // @ac:DEC-20-1:AC-002
    @Test
    void evaluatesJsonGrammarAndReturnsEachRowsMetadata() throws Exception {
        String body = """
                {
                  "namespace": "Account",
                  "rule": {
                    "name": "active-high-balance",
                    "condition": {
                      "logic": "ALL",
                      "conditions": [
                        {"field": "balance", "operator": "GREATER_THAN", "value": 100},
                        {"field": "status", "operator": "EQUALS", "value": "active"}
                      ]
                    }
                  },
                  "rows": [
                    {"metadata": {"customerId": "C7", "accountNumber": "A7"},
                     "attributes": {"balance": 150, "status": "active"}},
                    {"metadata": {"tenantRef": "T8", "walletRef": "W8"},
                     "attributes": {"balance": 75, "status": "active"}}
                  ]
                }
                """;

        mvc.perform(post("/api/evaluate/group")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.namespace").value("Account"))
                .andExpect(jsonPath("$.results[0].metadata.customerId").value("C7"))
                .andExpect(jsonPath("$.results[0].metadata.accountNumber").value("A7"))
                .andExpect(jsonPath("$.results[0].matched").value(true))
                .andExpect(jsonPath("$.results[1].metadata.tenantRef").value("T8"))
                .andExpect(jsonPath("$.results[1].metadata.walletRef").value("W8"))
                .andExpect(jsonPath("$.results[1].matched").value(false));
    }

    // @ac:DEC-20-1:REQ-001
    @Test
    void preservesRowwiseInvariantAcrossSeededInputs() {
        Random random = new Random(1337L);
        RuleDefinition rule = accountRule();

        for (int i = 0; i < 200; i++) {
            int balance = random.nextInt(201);
            String accountStatus = random.nextBoolean() ? "active" : "inactive";
            Map<String, Object> metadata = Map.of(
                    "customerId", "customer-" + i,
                    "accountNumber", "account-" + i
            );
            EvaluationGroupRow row = new EvaluationGroupRow();
            row.setMetadata(metadata);
            row.setAttributes(Map.of("balance", balance, "status", accountStatus));

            EvaluationGroupRequest request = new EvaluationGroupRequest();
            request.setNamespace("Account");
            request.setRule(rule);
            request.setRows(List.of(row));

            var result = service.evaluateGroup(request).results().get(0);
            assertEquals(balance > 100 && accountStatus.equals("active"), result.matched());
            assertEquals(metadata, result.metadata());
        }
    }

    // @ac:DEC-20-1:REQ-001
    @Test
    void rejectsGroupRequestMissingRequiredRule() throws Exception {
        String body = """
                {
                  "namespace": "Account",
                  "rows": [
                    {"metadata": {"customerId": "C1", "accountNumber": "A1"},
                     "attributes": {"balance": 101, "status": "active"}}
                  ]
                }
                """;

        mvc.perform(post("/api/evaluate/group")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsMissingNamespaceRowsOrRowFields() throws Exception {
        List<String> invalidBodies = List.of(
                """
                {
                  "rule": {"name": "r", "condition": {"field": "balance", "operator": "GT", "value": 100}},
                  "rows": [{"metadata": {"accountNumber": "A1"}, "attributes": {"balance": 101}}]
                }
                """,
                """
                {
                  "namespace": "Account",
                  "rule": {"name": "r", "condition": {"field": "balance", "operator": "GT", "value": 100}}
                }
                """,
                """
                {
                  "namespace": "Account",
                  "rule": {"name": "r", "condition": {"field": "balance", "operator": "GT", "value": 100}},
                  "rows": [{"attributes": {"balance": 101}}]
                }
                """,
                """
                {
                  "namespace": "Account",
                  "rule": {"name": "r", "condition": {"field": "balance", "operator": "GT", "value": 100}},
                  "rows": [{"metadata": {"accountNumber": "A1"}}]
                }
                """,
                """
                {
                  "namespace": "Account",
                  "rule": {"name": "r", "condition": {"field": "balance", "operator": "GT", "value": 100}},
                  "rows": [null]
                }
                """
        );

        for (String body : invalidBodies) {
            mvc.perform(post("/api/evaluate/group")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest());
        }
    }

    private RuleDefinition accountRule() {
        ConditionNode highBalance = ConditionNode.leaf(
                "balance",
                ComparisonOperator.GREATER_THAN,
                100
        );
        ConditionNode activeStatus = ConditionNode.leaf(
                "status",
                ComparisonOperator.EQUALS,
                "active"
        );
        RuleDefinition rule = new RuleDefinition();
        rule.setName("active-high-balance");
        rule.setCondition(ConditionNode.all(List.of(highBalance, activeStatus)));
        return rule;
    }
}
