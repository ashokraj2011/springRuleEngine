package com.ruleengine;

import com.ruleengine.engine.FieldResolver;
import com.ruleengine.engine.OutputTemplateResolver;
import com.ruleengine.engine.RuleEvaluator;
import com.ruleengine.engine.RuleValidationException;
import com.ruleengine.engine.RuleValidator;
import com.ruleengine.engine.ValueComparator;
import com.ruleengine.model.ComparisonOperator;
import com.ruleengine.model.ConditionNode;
import com.ruleengine.model.EvaluationResponse;
import com.ruleengine.model.GroupMatchMode;
import com.ruleengine.model.LogicalOperator;
import com.ruleengine.model.RuleDefinition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvaluationGroupTest {

    private RuleEvaluator evaluator;
    private RuleValidator validator;

    @BeforeEach
    void setUp() {
        FieldResolver fieldResolver = new FieldResolver();
        ValueComparator comparator = new ValueComparator();
        validator = new RuleValidator(comparator, 20);
        OutputTemplateResolver outputTemplateResolver = new OutputTemplateResolver(fieldResolver);
        evaluator = new RuleEvaluator(fieldResolver, comparator, validator, outputTemplateResolver);
    }

    private RuleDefinition accountRule(GroupMatchMode mode) {
        RuleDefinition rule = new RuleDefinition();
        rule.setName("active-funded-account");
        rule.setCondition(ConditionNode.group("accounts", mode, List.of(
                ConditionNode.leaf("balance", ComparisonOperator.GREATER_THAN, 100),
                ConditionNode.leaf("status", ComparisonOperator.EQUALS, "ACTIVE")
        )));
        rule.setOnMatch(Map.of("eligible", true));
        rule.setOnNoMatch(Map.of("eligible", false));
        return rule;
    }

    // @ac:EVAL-GROUPS:AC-001
    @Test
    void anyMatchesWhenSingleRowSatisfiesAllPredicates() {
        Map<String, Object> data = Map.of(
                "accounts", List.of(
                        Map.of("id", "A1", "balance", 200, "status", "ACTIVE"),
                        Map.of("id", "A2", "balance", 50, "status", "CLOSED")
                )
        );
        EvaluationResponse response = evaluator.evaluate(accountRule(GroupMatchMode.ANY), data, true);
        assertTrue(response.matched());
        assertEquals(true, response.output().get("eligible"));
        assertNotNull(response.trace());
        assertTrue(response.trace().matched());
    }

    // @ac:EVAL-GROUPS:AC-001
    @Test
    void anyDoesNotMatchWhenPredicatesOnlyMatchAcrossDifferentRows() {
        Map<String, Object> data = Map.of(
                "accounts", List.of(
                        Map.of("id", "A1", "balance", 200, "status", "CLOSED"),
                        Map.of("id", "A2", "balance", 50, "status", "ACTIVE")
                )
        );
        EvaluationResponse response = evaluator.evaluate(accountRule(GroupMatchMode.ANY), data, true);
        assertFalse(response.matched());
        assertEquals(false, response.output().get("eligible"));
    }

    // @ac:EVAL-GROUPS:AC-001
    @Test
    void rowRelativeScopingDoesNotLeakOuterFields() {
        RuleDefinition rule = new RuleDefinition();
        rule.setName("outer-scope-blocked");
        rule.setCondition(ConditionNode.group("accounts", GroupMatchMode.ANY, List.of(
                ConditionNode.leaf("tier", ComparisonOperator.EQUALS, "GOLD")
        )));
        Map<String, Object> data = Map.of(
                "tier", "GOLD",
                "accounts", List.of(Map.of("id", "A1", "balance", 200, "status", "ACTIVE"))
        );
        EvaluationResponse response = evaluator.evaluate(rule, data, false);
        assertFalse(response.matched());
    }

    // @ac:EVAL-GROUPS:AC-002
    @Test
    void allAndNoneQuantifiersAcrossRows() {
        Map<String, Object> allActive = Map.of(
                "accounts", List.of(
                        Map.of("id", "A1", "balance", 150, "status", "ACTIVE"),
                        Map.of("id", "A2", "balance", 300, "status", "ACTIVE")
                )
        );
        Map<String, Object> oneClosed = Map.of(
                "accounts", List.of(
                        Map.of("id", "A1", "balance", 150, "status", "ACTIVE"),
                        Map.of("id", "A2", "balance", 300, "status", "CLOSED")
                )
        );

        assertTrue(evaluator.evaluate(accountRule(GroupMatchMode.ALL), allActive, false).matched());
        assertFalse(evaluator.evaluate(accountRule(GroupMatchMode.ALL), oneClosed, false).matched());

        RuleDefinition noneSuspended = new RuleDefinition();
        noneSuspended.setName("no-suspended");
        noneSuspended.setCondition(ConditionNode.group("accounts", GroupMatchMode.NONE, List.of(
                ConditionNode.leaf("status", ComparisonOperator.EQUALS, "SUSPENDED")
        )));
        assertTrue(evaluator.evaluate(noneSuspended, oneClosed, false).matched());

        Map<String, Object> hasSuspended = Map.of(
                "accounts", List.of(Map.of("id", "A1", "balance", 0, "status", "SUSPENDED"))
        );
        assertFalse(evaluator.evaluate(noneSuspended, hasSuspended, false).matched());
    }

    // @ac:EVAL-GROUPS:AC-002
    @Test
    void emptyNullAndMissingCollectionFollowsQuantifierGuard() {
        List<Map<String, Object>> emptyInputs = List.of(
                Map.of(),
                Map.of("accounts", List.of()),
                new java.util.HashMap<>() {{
                    put("accounts", null);
                }}
        );

        for (Map<String, Object> data : emptyInputs) {
            assertFalse(evaluator.evaluate(accountRule(GroupMatchMode.ANY), data, false).matched());
            assertFalse(evaluator.evaluate(accountRule(GroupMatchMode.ALL), data, false).matched());
            assertTrue(evaluator.evaluate(accountRule(GroupMatchMode.NONE), data, false).matched());
        }
    }

    // @ac:EVAL-GROUPS:AC-002
    @Test
    void invalidGroupGrammarAndMalformedRowDataThrowValidationException() {
        ConditionNode mixedWithLogic = ConditionNode.group("accounts", GroupMatchMode.ANY, List.of(
                ConditionNode.leaf("status", ComparisonOperator.EQUALS, "ACTIVE")
        ));
        mixedWithLogic.setLogic(LogicalOperator.ALL);
        RuleDefinition badRule1 = new RuleDefinition();
        badRule1.setName("mixed-logic");
        badRule1.setCondition(mixedWithLogic);
        assertFalse(validator.validate(badRule1).valid());

        ConditionNode emptyConditions = ConditionNode.group("accounts", GroupMatchMode.ANY, List.of());
        RuleDefinition badRule2 = new RuleDefinition();
        badRule2.setName("empty-conditions");
        badRule2.setCondition(emptyConditions);
        assertFalse(validator.validate(badRule2).valid());

        RuleDefinition validRule = accountRule(GroupMatchMode.ANY);
        assertThrows(RuleValidationException.class,
                () -> evaluator.evaluate(validRule, Map.of("accounts", "not-a-list"), false));
        assertThrows(RuleValidationException.class,
                () -> evaluator.evaluate(validRule, Map.of("accounts", List.of("not-a-map")), false));
    }

    // @ac:EVAL-GROUPS:AC-003
    @Test
    void defaultMatchModeIsAnyWhenOmitted() {
        RuleDefinition rule = new RuleDefinition();
        rule.setName("default-mode");
        rule.setCondition(ConditionNode.group("accounts", List.of(
                ConditionNode.leaf("balance", ComparisonOperator.GREATER_THAN, 100),
                ConditionNode.leaf("status", ComparisonOperator.EQUALS, "ACTIVE")
        )));
        rule.getCondition().setMatchMode(null);

        Map<String, Object> data = Map.of(
                "accounts", List.of(
                        Map.of("id", "A1", "balance", 50, "status", "ACTIVE"),
                        Map.of("id", "A2", "balance", 250, "status", "ACTIVE")
                )
        );
        assertTrue(evaluator.evaluate(rule, data, false).matched());
    }
}
