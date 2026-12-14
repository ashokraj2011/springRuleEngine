package com.ruleengine.engine;

import com.ruleengine.engine.SqlLikePredicateParser.ParsedPredicate;
import com.ruleengine.model.EvaluationResponse;
import com.ruleengine.model.GroupedEvaluationResponse;
import com.ruleengine.model.RuleDefinition;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

// @clause:ASHOK-101:REQ-001
// @clause:ASHOK-101:REQ-002
// @clause:ASHOK-101:AC-001
// @clause:ASHOK-101:AC-002
@Component
public class GroupedRuleEvaluator {

    private final SqlLikePredicateParser parser;
    private final RuleEvaluator ruleEvaluator;

    public GroupedRuleEvaluator(SqlLikePredicateParser parser, RuleEvaluator ruleEvaluator) {
        this.parser = parser;
        this.ruleEvaluator = ruleEvaluator;
    }

    public GroupedEvaluationResponse evaluate(
            String expression,
            Map<String, List<Map<String, Object>>> data
    ) {
        ParsedPredicate predicate = parser.parse(expression);
        if (data == null || !data.containsKey(predicate.namespace()) || data.get(predicate.namespace()) == null) {
            throw new RuleValidationException(List.of(
                    "Input data must contain rows for namespace " + predicate.namespace()
            ));
        }

        RuleDefinition rule = new RuleDefinition();
        rule.setName("grouped-evaluation");
        rule.setCondition(predicate.condition());

        List<Boolean> matches = new ArrayList<>();
        for (Map<String, Object> row : data.get(predicate.namespace())) {
            EvaluationResponse result = ruleEvaluator.evaluate(
                    rule,
                    Collections.singletonMap(predicate.namespace(), row),
                    false
            );
            matches.add(result.matched());
        }
        return new GroupedEvaluationResponse(predicate.namespace(), matches);
    }
}
