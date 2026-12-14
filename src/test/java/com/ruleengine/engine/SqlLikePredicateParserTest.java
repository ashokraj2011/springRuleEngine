package com.ruleengine.engine;

import com.ruleengine.model.ComparisonOperator;
import com.ruleengine.model.ConditionNode;
import com.ruleengine.model.LogicalOperator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SqlLikePredicateParserTest {

    private final SqlLikePredicateParser parser = new SqlLikePredicateParser();

    // @ac:ASHOK-101:AC-002
    @Test
    void parsesTheSupportedAccountGrammar() {
        var parsed = parser.parse("account.balance > 100 AND account.status = 'active'");

        assertEquals("account", parsed.namespace());
        assertEquals(LogicalOperator.ALL, parsed.condition().getLogic());
        List<ConditionNode> conditions = parsed.condition().getConditions();
        assertEquals(2, conditions.size());
        assertEquals("account.balance", conditions.get(0).getField());
        assertEquals(ComparisonOperator.GREATER_THAN, conditions.get(0).getOperator());
        assertEquals(new BigDecimal("100"), conditions.get(0).getValue());
        assertEquals("account.status", conditions.get(1).getField());
        assertEquals(ComparisonOperator.EQUALS, conditions.get(1).getOperator());
        assertEquals("active", conditions.get(1).getValue());
    }

    // @ac:ASHOK-101:REQ-003
    @Test
    void parsesGeneratedPredicatesIntoEquivalentConditionTrees() {
        Random random = new Random(7331L);
        for (int iteration = 0; iteration < 200; iteration++) {
            String namespace = "ns" + iteration;
            String attribute = "field" + random.nextInt(10_000);
            int threshold = random.nextInt(20_001) - 10_000;
            String state = "value" + random.nextInt(10_000);
            String expression = namespace + "." + attribute + " > " + threshold
                    + " AND " + namespace + ".state = '" + state + "'";

            var parsed = parser.parse(expression);

            assertEquals(namespace, parsed.namespace(), "generated predicate " + iteration);
            assertEquals(LogicalOperator.ALL, parsed.condition().getLogic());
            List<ConditionNode> conditions = parsed.condition().getConditions();
            assertEquals(2, conditions.size());
            assertEquals(namespace + "." + attribute, conditions.get(0).getField());
            assertEquals(ComparisonOperator.GREATER_THAN, conditions.get(0).getOperator());
            assertEquals(BigDecimal.valueOf(threshold), conditions.get(0).getValue());
            assertEquals(namespace + ".state", conditions.get(1).getField());
            assertEquals(ComparisonOperator.EQUALS, conditions.get(1).getOperator());
            assertEquals(state, conditions.get(1).getValue());
        }
    }

    // @ac:ASHOK-101:AC-002
    @Test
    void rejectsUnsupportedAndCrossNamespaceExpressions() {
        assertThrows(RuleValidationException.class,
                () -> parser.parse("account.balance >= 100"));
        assertThrows(RuleValidationException.class,
                () -> parser.parse("account.balance > 100 OR account.status = 'active'"));
        assertThrows(RuleValidationException.class,
                () -> parser.parse("account.balance > 100 AND invoice.status = 'active'"));
    }

    @Test
    void permitsTrailingWhitespaceAndDoubledQuotesInStringLiterals() {
        var parsed = parser.parse("account.status = 'active''s'   ");

        assertEquals("active's", parsed.condition().getValue());
    }
}
