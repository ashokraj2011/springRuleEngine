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

    // @ac:TASK-1:REQ-001 Covers ascending/descending order, first/last selection, and N above the record count.
    // @ac:TASK-1:REQ-002 Verifies one independent rule result for each selected record.
    @Test
    void filteredEvaluationSortsAndEvaluatesRequestedRecords() throws Exception {
        String[][] cases = {
                {"ASC", "FIRST", "low", "mid", "true", "false"},
                {"ASC", "LAST", "mid", "high", "false", "true"},
                {"DESC", "FIRST", "high", "mid", "true", "false"},
                {"DESC", "LAST", "mid", "low", "false", "true"}
        };
        for (String[] testCase : cases) {
            String body = """
                {"rule":{"name":"filter","sortField":"score",
                  "condition":{"field":"pass","operator":"EQUALS","value":true},
                  "onMatch":{"record":"${id}"},"onNoMatch":{"record":"${id}"}},
                 "records":[
                   {"id":"low","score":1,"pass":true},
                   {"id":"mid","score":2,"pass":false},
                   {"id":"high","score":3,"pass":true}],
                 "sortOrder":"%s","selectionEnd":"%s","n":2,"includeTrace":false}
                """.formatted(testCase[0], testCase[1]);
            boolean firstMatches = Boolean.parseBoolean(testCase[4]);
            boolean secondMatches = Boolean.parseBoolean(testCase[5]);

            mvc.perform(post("/api/evaluate/filtered")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].output.record").value(testCase[2]))
                    .andExpect(jsonPath("$[1].output.record").value(testCase[3]))
                    .andExpect(jsonPath("$[0].matched").value(firstMatches))
                    .andExpect(jsonPath("$[1].matched").value(secondMatches));
        }

        String overLimit = """
            {"rule":{"name":"filter","sortField":"score",
              "condition":{"field":"pass","operator":"EQUALS","value":true},
              "onMatch":{"record":"${id}"}},
             "records":[{"id":"low","score":1,"pass":true},{"id":"high","score":2,"pass":true}],
             "sortOrder":"ASC","selectionEnd":"FIRST","n":5,"includeTrace":false}
            """;
        mvc.perform(post("/api/evaluate/filtered")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(overLimit))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    // @ac:TASK-1:REQ-001 Equal sort values retain their original input order at the selection boundary.
    @Test
    void filteredEvaluationPreservesInputOrderForTies() throws Exception {
        String body = """
            {"rule":{"name":"filter","sortField":"score",
              "condition":{"field":"active","operator":"EQUALS","value":true},
              "onMatch":{"record":"${id}"}},
             "records":[
               {"id":"tie-b","score":1,"active":true},
               {"id":"tie-a","score":1,"active":true},
               {"id":"later","score":2,"active":true}],
             "sortOrder":"ASC","selectionEnd":"FIRST","n":2,"includeTrace":false}
            """;

        mvc.perform(post("/api/evaluate/filtered")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].output.record").value("tie-b"))
                .andExpect(jsonPath("$[1].output.record").value("tie-a"));
    }

    // @ac:TASK-1:REQ-001 A record without an orderable sort value rejects the whole request.
    @Test
    void filteredEvaluationRejectsMissingOrUnorderableSortValues() throws Exception {
        String missingSortValue = """
            {"rule":{"name":"filter","sortField":"score",
              "condition":{"field":"active","operator":"EQUALS","value":true}},
             "records":[{"score":1,"active":true},{"active":true}],
             "sortOrder":"ASC","selectionEnd":"FIRST","n":1}
            """;
        String nullSortValue = """
            {"rule":{"name":"filter","sortField":"score",
              "condition":{"field":"active","operator":"EQUALS","value":true}},
             "records":[{"score":1,"active":true},{"score":null,"active":true}],
             "sortOrder":"ASC","selectionEnd":"FIRST","n":1}
            """;
        String unorderableSortValues = """
            {"rule":{"name":"filter","sortField":"score",
              "condition":{"field":"active","operator":"EQUALS","value":true}},
             "records":[{"score":"one","active":true},{"score":true,"active":true}],
             "sortOrder":"ASC","selectionEnd":"FIRST","n":1}
            """;

        mvc.perform(post("/api/evaluate/filtered")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(missingSortValue))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/evaluate/filtered")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nullSortValue))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/evaluate/filtered")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(unorderableSortValues))
                .andExpect(status().isBadRequest());
    }

    // @ac:TASK-1:REQ-001 N must be positive.
    @Test
    void filteredEvaluationRejectsNonPositiveN() throws Exception {
        String body = """
            {"rule":{"name":"filter","sortField":"score",
              "condition":{"field":"active","operator":"EQUALS","value":true}},
             "records":[{"score":1,"active":true}],
             "sortOrder":"ASC","selectionEnd":"FIRST","n":0}
            """;

        mvc.perform(post("/api/evaluate/filtered")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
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
