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

    // @ac:DEC-17-2:AC-001
    // @ac:DEC-17-2:AC-002
    // @ac:DEC-17-2:REQ-002
    @Test
    void evaluationGroupMatchesActiveBalanceAboveBoundaryPerRow() throws Exception {
        String body = """
            {"rule":{"name":"active-account","condition":{"logic":"EVALUATION_GROUP","conditions":[
              {"field":"balance","operator":"GT","value":100},
              {"field":"status","operator":"EQUALS","value":"active"}]}},
             "rows":[
              {"customerId":"C1","accountNumber":"A1","balance":101,"status":"active"},
              {"customerId":"C1","accountNumber":"A2","balance":100,"status":"active"},
              {"customerId":"C1","accountNumber":"A3","balance":150,"status":"inactive"}],
             "metadataFields":["customerId","accountNumber"]}
            """;
        mvc.perform(post("/api/evaluate/groups").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEvaluated").value(3))
                .andExpect(jsonPath("$.results[0].result.matched").value(true))
                .andExpect(jsonPath("$.results[1].result.matched").value(false))
                .andExpect(jsonPath("$.results[2].result.matched").value(false));
    }

    // @ac:DEC-17-2:AC-003
    // @ac:DEC-17-2:REQ-003
    @Test
    void evaluationGroupPreservesPrimaryKeyMetadataPerRow() throws Exception {
        String body = """
            {"rule":{"name":"account-check","condition":{"logic":"EVALUATION_GROUP","conditions":[
              {"field":"balance","operator":"GT","value":100},
              {"field":"status","operator":"EQUALS","value":"active"}]}},
             "rows":[
              {"customerId":"C1","accountNumber":"A1","balance":101,"status":"active"},
              {"customerId":"C1","accountNumber":"A2","balance":50,"status":"active"}]}
            """;
        mvc.perform(post("/api/evaluate/groups").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results[0].metadata.customerId").value("C1"))
                .andExpect(jsonPath("$.results[0].metadata.accountNumber").value("A1"))
                .andExpect(jsonPath("$.results[1].metadata.accountNumber").value("A2"))
                .andExpect(jsonPath("$.results[0].result.matched").value(true))
                .andExpect(jsonPath("$.results[1].result.matched").value(false));
    }

    // @ac:DEC-17-2:AC-004
    // @ac:DEC-17-2:REQ-004
    @Test
    void evaluationGroupRejectsInvalidRuleGrammar() throws Exception {
        String body = """
            {"rule":{"name":"bad-group","condition":{"logic":"EVALUATION_GROUP","conditions":[]}},
             "rows":[{"customerId":"C1","accountNumber":"A1","balance":101,"status":"active"}],
             "metadataFields":["customerId","accountNumber"]}
            """;
        mvc.perform(post("/api/evaluate/groups").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }
}
