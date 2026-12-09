package com.ruleengine.engine;

import com.ruleengine.model.ComparisonOperator;
import com.ruleengine.model.ConditionNode;
import com.ruleengine.model.LogicalOperator;
import com.ruleengine.model.RuleDefinition;
import com.ruleengine.model.ValidationResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

@Component
public class RuleValidator {

    private final int maxNestingDepth;
    private final ValueComparator comparator;

    public RuleValidator(
            ValueComparator comparator,
            @Value("${rule-engine.max-nesting-depth:20}") int maxNestingDepth
    ) {
        this.comparator = comparator;
        this.maxNestingDepth = maxNestingDepth;
    }

    public ValidationResult validate(RuleDefinition rule) {
        List<String> errors = new ArrayList<>();
        if (rule == null) {
            return ValidationResult.invalid(List.of("Rule definition must not be null"));
        }
        if (rule.getName() == null || rule.getName().isBlank()) {
            errors.add("Rule 'name' must not be blank");
        }
        if (rule.getCondition() == null) {
            errors.add("Rule 'condition' must not be null");
        } else {
            validateCondition(rule.getCondition(), "condition", 1, errors);
        }
        return errors.isEmpty() ? ValidationResult.ok() : ValidationResult.invalid(errors);
    }

    private void validateCondition(ConditionNode node, String path, int depth, List<String> errors) {
        if (node == null) {
            errors.add(path + ": condition node must not be null");
            return;
        }
        if (depth > maxNestingDepth) {
            errors.add(path + ": exceeds maximum condition nesting depth of " + maxNestingDepth);
            return;
        }

        boolean hasLogic = node.getLogic() != null;
        boolean hasLeafProps = node.getField() != null || node.getOperator() != null;

        if (!hasLogic && !hasLeafProps) {
            errors.add(path + ": must specify either logical 'logic' or leaf 'field' and 'operator'");
            return;
        }
        if (hasLogic && hasLeafProps) {
            errors.add(path + ": cannot mix logical operator ('logic') with leaf properties ('field'/'operator')");
            return;
        }

        if (hasLogic) {
            validateLogicalNode(node, path, depth, errors);
        } else {
            validateLeafNode(node, path, errors);
        }
    }

    private void validateLogicalNode(ConditionNode node, String path, int depth, List<String> errors) {
        LogicalOperator logic = node.getLogic();
        if (logic == LogicalOperator.NOT) {
            boolean hasSingle = node.getCondition() != null;
            boolean hasList = node.getConditions() != null && !node.getConditions().isEmpty();
            if (hasSingle && hasList) {
                errors.add(path + ": NOT operator should specify either 'condition' or single-item 'conditions', not both");
            } else if (hasSingle) {
                validateCondition(node.getCondition(), path + ".condition", depth + 1, errors);
            } else if (hasList) {
                if (node.getConditions().size() != 1) {
                    errors.add(path + ": NOT operator 'conditions' must contain exactly 1 child condition");
                } else {
                    validateCondition(node.getConditions().get(0), path + ".conditions[0]", depth + 1, errors);
                }
            } else {
                errors.add(path + ": NOT operator requires a child 'condition'");
            }
            return;
        }

        // ALL or ANY
        if (node.getCondition() != null) {
            errors.add(path + ": " + logic + " operator uses 'conditions' array, not singular 'condition'");
        }
        if (node.getConditions() == null || node.getConditions().isEmpty()) {
            errors.add(path + ": " + logic + " operator requires a non-empty 'conditions' array");
            return;
        }
        for (int i = 0; i < node.getConditions().size(); i++) {
            validateCondition(node.getConditions().get(i), path + ".conditions[" + i + "]", depth + 1, errors);
        }
    }

    private void validateLeafNode(ConditionNode node, String path, List<String> errors) {
        if (node.getField() == null || node.getField().isBlank()) {
            errors.add(path + ": leaf condition requires a non-blank 'field'");
        }
        if (node.getOperator() == null) {
            errors.add(path + ": leaf condition requires an 'operator'");
            return;
        }

        ComparisonOperator op = node.getOperator();
        boolean hasValue = node.getValue() != null;
        boolean hasValueField = node.getValueField() != null && !node.getValueField().isBlank();

        if (hasValue && hasValueField) {
            errors.add(path + ": specify either 'value' or 'valueField', not both");
            return;
        }

        if (op.requiresValue() && !hasValue && !hasValueField) {
            errors.add(path + ": operator " + op + " requires a 'value' or 'valueField'");
            return;
        }

        if (!op.requiresValue() && (hasValue || hasValueField)) {
            errors.add(path + ": operator " + op + " does not accept 'value' or 'valueField'");
            return;
        }

        if (hasValue) {
            validateLiteralValue(op, node.getValue(), path, errors);
        }
    }

    private void validateLiteralValue(ComparisonOperator op, Object value, String path, List<String> errors) {
        switch (op) {
            case BETWEEN -> {
                if (!(value instanceof List<?> list) || list.size() != 2) {
                    errors.add(path + ": BETWEEN operator requires a 2-element list [min, max]");
                } else if (list.get(0) == null || list.get(1) == null) {
                    errors.add(path + ": BETWEEN bounds must not be null");
                }
            }
            case IN, NOT_IN, CONTAINS_ALL, CONTAINS_ANY, HAS_NON_OF -> {
                if (!(value instanceof Collection<?>)) {
                    errors.add(path + ": operator " + op + " requires a list/array value");
                } else if (op == ComparisonOperator.HAS_NON_OF
                        && ((Collection<?>) value).stream().anyMatch(Objects::isNull)) {
                    errors.add(path + ": operator HAS_NON_OF does not accept null list values");
                }
            }
            case MATCHES_REGEX -> {
                if (!(value instanceof String patternStr)) {
                    errors.add(path + ": MATCHES_REGEX operator requires a string regex pattern");
                } else {
                    try {
                        Pattern.compile(patternStr);
                    } catch (PatternSyntaxException ex) {
                        errors.add(path + ": invalid regex pattern '" + patternStr + "': " + ex.getDescription());
                    }
                }
            }
            case SIZE_EQUALS, SIZE_GREATER_THAN, SIZE_LESS_THAN -> {
                if (comparator.toBigDecimal(value).isEmpty()) {
                    errors.add(path + ": operator " + op + " requires a numeric value");
                }
            }
            default -> {
                // Other operators accept any scalar/object value
            }
        }
    }
}
