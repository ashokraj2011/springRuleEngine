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

    // @ac:ASHOK-2701:REQ-003 verifies existing requests remain unchanged when pre-filter is omitted.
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

    // @ac:ASHOK-2701:AC-001 covers API propagation and evaluation of the selected items.
    // @ac:ASHOK-2701:REQ-002 verifies selection occurs before evaluating the rule.
    @Test
    void preFilterSelectsFirstAndLastItemsBeforeRuleEvaluation() throws Exception {
        String body = """
            {"rule":{"name":"selected-row","condition":{"field":"rows[*].id","operator":"CONTAINS","value":"high"},
              "onMatch":{"selected":true},"onNoMatch":{"selected":false}},
             "data":{"rows":[{"id":"high","score":9},{"id":"low","score":2}]},
             "preFilter":{"collectionField":"rows","sortAttribute":"score","n":1,"selection":"FIRST"}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matched").value(false))
                .andExpect(jsonPath("$.output.selected").value(false));

        String lastBody = body.replace("\"selection\":\"FIRST\"", "\"selection\":\"LAST\"");
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(lastBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matched").value(true))
                .andExpect(jsonPath("$.output.selected").value(true));
    }

    // @ac:ASHOK-2701:REQ-002 verifies preprocessing reaches batch and stored-rule evaluation paths.
    @Test
    void preFilterIsAppliedToBatchAndStoredRuleEvaluation() throws Exception {
        String rule = """
            {"name":"selected-row","condition":{"field":"rows[*].id","operator":"CONTAINS","value":"high"}}
            """;
        String data = """
            {"rows":[{"id":"high","score":9},{"id":"low","score":2}]}
            """;
        String firstFilter = """
            {"collectionField":"rows","sortAttribute":"score","n":1,"selection":"FIRST"}
            """;
        String batchBody = """
            {"rules":[%s],"data":%s,"preFilter":%s}
            """.formatted(rule, data, firstFilter);
        mvc.perform(post("/api/evaluate/batch").contentType(MediaType.APPLICATION_JSON).content(batchBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results[0].matched").value(false));

        String storedRule = """
            {"id":"prefilter-stored","name":"selected-row",
             "condition":{"field":"rows[*].id","operator":"CONTAINS","value":"high"}}
            """;
        mvc.perform(post("/api/rules").contentType(MediaType.APPLICATION_JSON).content(storedRule))
                .andExpect(status().isCreated());

        String lastFilter = """
            {"collectionField":"rows","sortAttribute":"score","n":1,"selection":"LAST"}
            """;
        String storedRequest = """
            {"data":%s,"preFilter":%s}
            """.formatted(data, lastFilter);
        mvc.perform(post("/api/rules/prefilter-stored/evaluate")
                        .contentType(MediaType.APPLICATION_JSON).content(storedRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matched").value(true));
        mvc.perform(post("/api/rules/evaluate")
                        .contentType(MediaType.APPLICATION_JSON).content(storedRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results[0].matched").value(true));
    }

    // @ac:ASHOK-2701:REQ-004 verifies required pre-filter fields and invalid N are rejected.
    @Test
    void invalidPreFilterIsRejectedBeforeEvaluation() throws Exception {
        String negativeN = """
            {"rule":{"name":"r","condition":{"field":"x","operator":"EQUALS","value":1}},
             "data":{"rows":[{"x":1}]},
             "preFilter":{"collectionField":"rows","sortAttribute":"x","n":-1,"selection":"FIRST"}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(negativeN))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request validation failed"));

        String missingN = """
            {"rule":{"name":"r","condition":{"field":"x","operator":"EQUALS","value":1}},
             "data":{"rows":[{"x":1}]},
             "preFilter":{"collectionField":"rows","sortAttribute":"x","selection":"FIRST"}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(missingN))
                .andExpect(status().isBadRequest());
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
