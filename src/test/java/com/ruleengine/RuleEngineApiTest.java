package com.ruleengine;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruleengine.engine.FieldResolver;
import com.ruleengine.model.ConditionNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.Random;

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
    FieldResolver fieldResolver;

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

    // @ac:DEC-27:AC-001
    // @ac:DEC-27:REQ-001
    @Test
    void evaluatesGroupedRowsAndPreservesKeys() throws Exception {
        String body = """
            {"rule":{"name":"grouped-account","condition":{"logic":"ALL","conditions":[
              {"field":{"name":"account_type","namespace":"accounts","evaluation_group":"1","key_fields":["customer_id","account_number"]},"operator":"EQUALS","value":"BROKERAGE"},
              {"field":{"name":"balances.total","namespace":"accounts","evaluation_group":"1","key_fields":["customer_id","account_number"]},"operator":"GT","value":100},
              {"field":{"name":"status","namespace":"accounts","evaluation_group":"1","key_fields":["customer_id","account_number"]},"operator":"EQUALS","value":"ACTIVE"}]}},
             "data":{"accounts":[
              {"customer_id":"C1","account_number":"A1","account_type":"BROKERAGE","balances":{"total":101},"status":"ACTIVE"},
              {"customer_id":"C1","account_number":"A2","account_type":"BROKERAGE","balances":{"total":100},"status":"ACTIVE"},
              {"customer_id":"C2","account_number":"A3","account_type":"BROKERAGE","balances":{"total":200},"status":"INACTIVE"}]}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matched").value(true))
                .andExpect(jsonPath("$.rowResults.length()").value(1))
                .andExpect(jsonPath("$.rowResults[0].keys.customer_id").value("C1"))
                .andExpect(jsonPath("$.rowResults[0].keys.account_number").value("A1"));
    }

    // @ac:DEC-27:AC-002
    // @ac:DEC-27:REQ-003
    @Test
    void rejectsGroupedRowsWithMissingOrDuplicateKeys() throws Exception {
        String body = """
            {"rule":{"name":"grouped-account","condition":{"field":{"name":"status","namespace":"accounts","evaluation_group":"1","key_fields":["account_number"]},"operator":"EQUALS","value":"ACTIVE"}},
             "data":{"accounts":[{"status":"ACTIVE"},{"status":"ACTIVE"}]}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());

        String duplicate = body.replace("\"account_number\"]", "\"account_number\"]")
                .replace("{\"status\":\"ACTIVE\"},{\"status\":\"ACTIVE\"}",
                        "{\"account_number\":\"A1\",\"status\":\"ACTIVE\"},{\"account_number\":\"A1\",\"status\":\"ACTIVE\"}");
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(duplicate))
                .andExpect(status().isBadRequest());
    }

    // @ac:DEC-27:AC-002
    @Test
    void rejectsMalformedGroupedFieldPath() throws Exception {
        String body = """
            {"rule":{"name":"grouped-path","condition":{"field":{"name":"balances[","namespace":"accounts","evaluation_group":"1","key_fields":["account_number"]},"operator":"EQUALS","value":100}},
             "data":{"accounts":[{"account_number":"A1","balances":100}]}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    // @ac:DEC-27:AC-002
    @Test
    void resolverRejectsUnbalancedBracketPaths() {
        org.junit.jupiter.api.Assertions.assertFalse(
                fieldResolver.resolve(java.util.Map.of("balances", 100), "balances[").exists()
        );
    }

    // @ac:DEC-27:AC-001
    @Test
    void resolverRejectsNullPaths() {
        org.junit.jupiter.api.Assertions.assertFalse(
                fieldResolver.resolve(java.util.Map.of("balances", 100), null).exists()
        );
    }

    // @ac:DEC-27:AC-002
    @Test
    void rejectsDuplicateKeyFields() throws Exception {
        String body = """
            {"rule":{"name":"grouped-keys","condition":{"field":{"name":"status","namespace":"accounts","evaluation_group":"1","key_fields":["account_number","account_number"]},"operator":"EQUALS","value":"ACTIVE"}},
             "data":{"accounts":[{"account_number":"A1","status":"ACTIVE"}]}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    // @ac:DEC-27:AC-002
    @Test
    void rejectsNonStringKeyFields() throws Exception {
        String body = """
            {"rule":{"name":"invalid-keys","condition":{"field":{"name":"status","namespace":"accounts","evaluation_group":"1","key_fields":["account_number",null]},"operator":"EQUALS","value":"ACTIVE"}},
             "data":{"accounts":[{"account_number":"A1","status":"ACTIVE"}]}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    // @ac:DEC-27:AC-002
    @Test
    void rejectsIncompleteGroupedMetadata() throws Exception {
        String body = """
            {"rule":{"name":"incomplete-group","condition":{"field":{"name":"status","namespace":"accounts","key_fields":["account_number"]},"operator":"EQUALS","value":"ACTIVE"}},
             "data":{"accounts":[{"account_number":"A1","status":"ACTIVE"}]}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    // @ac:DEC-27:AC-002
    @Test
    void rejectsMissingGroupedNamespace() throws Exception {
        String body = """
            {"rule":{"name":"missing-namespace","condition":{"field":{"name":"status","evaluation_group":"1","key_fields":["account_number"]},"operator":"EQUALS","value":"ACTIVE"}},
             "data":{"accounts":[{"account_number":"A1","status":"ACTIVE"}]}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    // @ac:DEC-27:AC-002
    @Test
    void rejectsMixedGroupedAndLegacyLeaves() throws Exception {
        String body = """
            {"rule":{"name":"mixed-group","condition":{"logic":"ALL","conditions":[
              {"field":{"name":"status","namespace":"accounts","evaluation_group":"1","key_fields":["account_number"]},"operator":"EQUALS","value":"ACTIVE"},
              {"field":"customer.region","operator":"EQUALS","value":"US"}]}},
             "data":{"accounts":[{"account_number":"A1","status":"ACTIVE"}],"customer":{"region":"US"}}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    // @ac:DEC-27:REQ-002
    @Test
    void preservesDatasourceMetadataWhenReadingGroupedField() throws Exception {
        ConditionNode node = objectMapper.readTree("""
            {"field":{"name":"status","namespace":"accounts","datasource":"CASGraphQL","evaluation_group":"1","key_fields":["account_number"]},"operator":"EQUALS","value":"ACTIVE"}
            """).traverse(objectMapper).readValueAs(ConditionNode.class);
        org.junit.jupiter.api.Assertions.assertEquals("CASGraphQL", node.getDatasource());
    }

    // @ac:DEC-27:AC-002
    @Test
    void propertyRejectsMalformedGroupedPaths() throws Exception {
        Random random = new Random(1338);
        for (int i = 0; i < 25; i++) {
            String path = "balances[" + random.nextInt(100);
            String body = """
                {"rule":{"name":"bad-path","condition":{"field":{"name":"%s","namespace":"accounts","evaluation_group":"1","key_fields":["account_number"]},"operator":"EQUALS","value":1}},
                 "data":{"accounts":[{"account_number":"A1","balances":1}]}}
                """.formatted(path);
            mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
    }

    // @ac:DEC-27:REQ-001
    @Test
    void propertyKeepsGroupedRowsIndependent() throws Exception {
        Random random = new Random(1339);
        for (int i = 0; i < 25; i++) {
            int matchingValue = random.nextInt(1000) + 1;
            String body = """
                {"rule":{"name":"grouped-property","condition":{"field":{"name":"amount","namespace":"accounts","evaluation_group":"1","key_fields":["account_number"]},"operator":"GT","value":0}},
                 "data":{"accounts":[{"account_number":"A1","amount":%d},{"account_number":"A2","amount":0}]}}
                """.formatted(matchingValue);
            mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.rowResults.length()").value(1))
                    .andExpect(jsonPath("$.rowResults[0].keys.account_number").value("A1"));
        }
    }

    // @ac:DEC-27:REQ-002
    @Test
    void preservesLegacyEvaluationAndEmptyGroupedResults() throws Exception {
        Random random = new Random(1337);
        for (int i = 0; i < 25; i++) {
            int threshold = random.nextInt(200);
            String body = """
                {"rule":{"name":"legacy","condition":{"field":"amount","operator":"GT","value":%d}},
                 "data":{"amount":%d}}
                """.formatted(threshold, threshold + 1);
            mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.matched").value(true));
        }

        String empty = """
            {"rule":{"name":"grouped-empty","condition":{"field":{"name":"status","namespace":"accounts","evaluation_group":"1","key_fields":["account_number"]},"operator":"EQUALS","value":"ACTIVE"}},
             "data":{"accounts":[]}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(empty))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matched").value(false))
                .andExpect(jsonPath("$.rowResults.length()").value(0));
    }
}
