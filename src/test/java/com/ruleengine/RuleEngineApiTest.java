package com.ruleengine;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

@SpringBootTest
@AutoConfigureMockMvc
class RuleEngineApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper objectMapper;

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

    // @property:HAS_NON_OF:REQ-001
    // @ac:HAS_NON_OF:AC-001
    @Test
    void hasNoneOfMatchesOnlyWhenNoCollectionValueOccurs() throws Exception {
        String body = """
            {"rule":{"name":"r","condition":{"field":"tags","operator":"HAS_NON_OF","value":["blocked","suspended"]}},
             "data":{"tags":["active","pending"]}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matched").value(true));

        String matchingBody = """
            {"rule":{"name":"r","condition":{"field":"tags","operator":"HAS_NON_OF","value":["blocked","suspended"]}},
             "data":{"tags":["active","blocked","active"]}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(matchingBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matched").value(false));
    }

    // @property:HAS_NON_OF:REQ-002
    // @ac:HAS_NON_OF:AC-001
    @Test
    void hasNoneOfHandlesEmptyAndInvalidExpectedLists() throws Exception {
        String emptyExpected = """
            {"rule":{"name":"r","condition":{"field":"tags","operator":"HAS_NON_OF","value":[]}},
             "data":{"tags":["active"]}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(emptyExpected))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matched").value(true));

        String emptyActual = """
            {"rule":{"name":"r","condition":{"field":"tags","operator":"HAS_NON_OF","value":["blocked"]}},
             "data":{"tags":[]}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(emptyActual))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matched").value(true));

        String missingActual = """
            {"rule":{"name":"r","condition":{"field":"missingTags","operator":"HAS_NON_OF","value":["blocked"]}},
             "data":{}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(missingActual))
                .andExpect(status().isBadRequest());

        String reorderedExpected = """
            {"rule":{"name":"r","condition":{"field":"tags","operator":"HAS_NON_OF","value":["suspended","blocked"]}},
             "data":{"tags":["active"]}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(reorderedExpected))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.matched").value(true));

        String nullExpected = """
            {"rule":{"name":"r","condition":{"field":"tags","operator":"HAS_NON_OF","value":[null]}},
             "data":{"tags":["active"]}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(nullExpected))
                .andExpect(status().isBadRequest());

        String invalidExpected = """
            {"rule":{"name":"r","condition":{"field":"tags","operator":"HAS_NON_OF","value":"blocked"}},
             "data":{"tags":["active"]}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(invalidExpected))
                .andExpect(status().isBadRequest());
    }

    // @property:HAS_NON_OF:REQ-001
    // @property:HAS_NON_OF:REQ-002
    // @property:HAS_NON_OF:AC-001
    // @property:REQ-001
    // @property:REQ-002
    // @ac:HAS_NON_OF:AC-001
    @Test
    void hasNoneOfPreservesTheNoOverlapInvariantAcrossGeneratedValues() throws Exception {
        List<Object> boundaryValues = List.of(
                0,
                -0.0d,
                1,
                -1,
                Integer.MAX_VALUE,
                Long.MAX_VALUE,
                "",
                "café",
                "東京"
        );

        for (int seed = 0; seed < 64; seed++) {
            Object candidate = boundaryValues.get(seed % boundaryValues.size());
            List<Object> candidates = seed % 3 == 0
                    ? List.of(candidate, candidate)
                    : List.of(candidate);
            List<Object> expected = seed % 2 == 0
                    ? List.of(candidate)
                    : List.of("absent-" + seed);
            boolean expectedMatch = seed % 2 != 0;

            MvcResult result = mvc.perform(post("/api/evaluate")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(hasNoneOfRequest(candidates, expected)))
                    .andReturn();
            assertEquals(200, result.getResponse().getStatus());
            boolean matched = objectMapper.readTree(result.getResponse().getContentAsString()).path("matched").asBoolean();
            assertEquals(expectedMatch, matched);
            if (expectedMatch) {
                assertTrue(matched);
            } else {
                assertFalse(matched);
            }
        }
    }

    @Test
    void invalidRuleReturns400() throws Exception {
        String body = """
            {"rule":{"name":"bad","condition":{"field":"x","operator":"BETWEEN","value":5}},"data":{}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());

        String nullBound = """
            {"rule":{"name":"bad","condition":{"field":"x","operator":"BETWEEN","value":[null,20]}},"data":{}}
            """;
        mvc.perform(post("/api/evaluate").contentType(MediaType.APPLICATION_JSON).content(nullBound))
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

    private String hasNoneOfRequest(List<?> candidates, List<?> expected) throws Exception {
        return objectMapper.writeValueAsString(Map.of(
                "rule", Map.of(
                        "name", "generated-has-none-of",
                        "condition", Map.of(
                                "field", "tags",
                                "operator", "HAS_NON_OF",
                                "value", expected)),
                "data", Map.of("tags", candidates)));
    }
}
