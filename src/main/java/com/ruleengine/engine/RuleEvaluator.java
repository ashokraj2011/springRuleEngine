package com.ruleengine.engine;

import com.ruleengine.model.BatchEvaluationResponse;
import com.ruleengine.model.ComparisonOperator;
import com.ruleengine.model.ConditionNode;
import com.ruleengine.model.ConditionTrace;
import com.ruleengine.model.EvaluationResponse;
import com.ruleengine.model.GroupedEvaluationResult;
import com.ruleengine.model.LogicalOperator;
import com.ruleengine.model.RuleDefinition;
import com.ruleengine.model.ValidationResult;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.regex.Pattern;

@Component
public class RuleEvaluator {

    private final FieldResolver fieldResolver;
    private final ValueComparator comparator;
    private final RuleValidator ruleValidator;
    private final OutputTemplateResolver outputTemplateResolver;

    public RuleEvaluator(
            FieldResolver fieldResolver,
            ValueComparator comparator,
            RuleValidator ruleValidator,
            OutputTemplateResolver outputTemplateResolver
    ) {
        this.fieldResolver = fieldResolver;
        this.comparator = comparator;
        this.ruleValidator = ruleValidator;
        this.outputTemplateResolver = outputTemplateResolver;
    }

    public EvaluationResponse evaluate(RuleDefinition rule, Map<String, Object> data, boolean includeTrace) {
        ValidationResult validation = ruleValidator.validate(rule);
        if (!validation.valid()) {
            throw new RuleValidationException(validation.errors());
        }

        long startNanos = System.nanoTime();
        Map<String, Object> safeData = data != null ? data : Map.of();

        if (!rule.isEnabled()) {
            double elapsedMs = nanosToMs(System.nanoTime() - startNanos);
            ConditionTrace disabledTrace = includeTrace
                    ? ConditionTrace.logical(null, false, "Rule is disabled; skipped evaluation", null)
                    : null;
            return new EvaluationResponse(
                    rule.getId(),
                    rule.getName(),
                    rule.getPriority(),
                    false,
                    false,
                    null,
                    elapsedMs,
                    disabledTrace
            );
        }

        ConditionTrace trace = evaluateNode(rule.getCondition(), safeData);
        boolean matched = trace.matched();
        Map<String, Object> template = matched ? rule.getOnMatch() : rule.getOnNoMatch();
        Map<String, Object> resolvedOutput = outputTemplateResolver.resolveMap(template, safeData);
        double elapsedMs = nanosToMs(System.nanoTime() - startNanos);

        return new EvaluationResponse(
                rule.getId(),
                rule.getName(),
                rule.getPriority(),
                true,
                matched,
                resolvedOutput,
                elapsedMs,
                includeTrace ? trace : null
        );
    }

    // @clause:EVALUATION-GROUPS-2:REQ-001 evaluates each configured row and retains key metadata.
    // @clause:EVALUATION-GROUPS-2:REQ-002 preserves input order and deterministic results.
    // @clause:EVALUATION-GROUPS-2:REQ-003 rejects invalid grouped rows before evaluation.
    public EvaluationResponse evaluateGrouped(
            RuleDefinition rule,
            List<Map<String, Object>> rows,
            List<String> groupingKeys
    ) {
        ValidationResult ruleValidation = ruleValidator.validate(rule);
        List<String> errors = new ArrayList<>(ruleValidation.errors());
        if (groupingKeys == null || groupingKeys.isEmpty()) {
            errors.add("groupingKeys must contain at least one key");
        } else if (groupingKeys.stream().anyMatch(key -> key == null || key.isBlank())) {
            errors.add("groupingKeys must not contain blank keys");
        }
        validateGroupedCondition(rule == null ? null : rule.getCondition(), "condition", errors);
        if (rows == null) {
            errors.add("Grouped input data must not be null");
        }
        if (!errors.isEmpty()) {
            throw new RuleValidationException(errors);
        }

        List<GroupedEvaluationResult> groupedResults = new ArrayList<>();
        long startNanos = System.nanoTime();
        for (int rowIndex = 0; rowIndex < rows.size(); rowIndex++) {
            Map<String, Object> row = rows.get(rowIndex);
            if (row == null) {
                errors.add("rows[" + rowIndex + "]: row must not be null");
                continue;
            }
            for (String key : groupingKeys) {
                if (!row.containsKey(key)) {
                    errors.add("rows[" + rowIndex + "]: missing grouping key '" + key + "'");
                }
            }
            validateGroupedRow(rule.getCondition(), row, rowIndex, errors);
            Map<String, Object> metadata = new LinkedHashMap<>();
            for (String key : groupingKeys) {
                if (row.containsKey(key)) {
                    metadata.put(key, row.get(key));
                }
            }
            boolean matched = rule.isEnabled() && evaluateNode(rule.getCondition(), row).matched();
            groupedResults.add(new GroupedEvaluationResult(metadata, matched));
        }
        if (!errors.isEmpty()) {
            throw new RuleValidationException(errors);
        }

        return new EvaluationResponse(
                rule.getId(),
                rule.getName(),
                rule.getPriority(),
                rule.isEnabled(),
                groupedResults.stream().allMatch(GroupedEvaluationResult::matched),
                null,
                nanosToMs(System.nanoTime() - startNanos),
                null,
                groupedResults
        );
    }

    private void validateGroupedCondition(ConditionNode node, String path, List<String> errors) {
        if (node == null) {
            errors.add(path + ": condition node must not be null");
            return;
        }
        if (node.isLogicalNode()) {
            if (node.getLogic() != LogicalOperator.ALL) {
                errors.add(path + ": grouped evaluation supports only ALL (AND) logical nodes");
                return;
            }
            if (node.getConditions() == null || node.getConditions().isEmpty()) {
                errors.add(path + ": ALL requires a non-empty conditions array");
                return;
            }
            for (int i = 0; i < node.getConditions().size(); i++) {
                validateGroupedCondition(node.getConditions().get(i), path + ".conditions[" + i + "]", errors);
            }
        } else if (node.getField() == null || node.getField().isBlank() || node.getOperator() == null) {
            errors.add(path + ": grouped leaf requires a field and operator");
        }
    }

    private void validateGroupedRow(
            ConditionNode node,
            Map<String, Object> row,
            int rowIndex,
            List<String> errors
    ) {
        if (node.isLogicalNode()) {
            for (ConditionNode child : node.getConditions()) {
                validateGroupedRow(child, row, rowIndex, errors);
            }
            return;
        }
        validateGroupedField(node.getField(), node.getValue(), row, rowIndex, errors);
        if (node.getValueField() != null && !node.getValueField().isBlank()) {
            validateGroupedFieldCompatibility(node.getField(), node.getValueField(), row, rowIndex, errors);
        }
    }

    private void validateGroupedField(
            String field,
            Object expected,
            Map<String, Object> row,
            int rowIndex,
            List<String> errors
    ) {
        FieldResolver.ResolvedField resolved = fieldResolver.resolve(row, field);
        if (!resolved.exists()) {
            errors.add("rows[" + rowIndex + "]: missing required field '" + field + "'");
            return;
        }
        if (expected instanceof Number && !(resolved.value() instanceof Number)
                || expected instanceof String && !(resolved.value() instanceof String)
                || expected instanceof Boolean && !(resolved.value() instanceof Boolean)
                || expected instanceof Collection<?> && !(resolved.value() instanceof Collection<?>)) {
            errors.add("rows[" + rowIndex + "]: field '" + field + "' has the wrong type");
        }
    }

    private void validateGroupedFieldCompatibility(
            String actualField,
            String expectedField,
            Map<String, Object> row,
            int rowIndex,
            List<String> errors
    ) {
        FieldResolver.ResolvedField actual = fieldResolver.resolve(row, actualField);
        FieldResolver.ResolvedField expected = fieldResolver.resolve(row, expectedField);
        if (!expected.exists()) {
            errors.add("rows[" + rowIndex + "]: missing required field '" + expectedField + "'");
        } else if (actual.exists() && actual.value() != null && expected.value() != null
                && !sameGroupedValueType(actual.value(), expected.value())) {
            errors.add("rows[" + rowIndex + "]: fields '" + actualField
                    + "' and '" + expectedField + "' have incompatible types");
        }
    }

    private boolean sameGroupedValueType(Object actual, Object expected) {
        if (actual instanceof Number && expected instanceof Number) {
            return true;
        }
        return actual.getClass().equals(expected.getClass());
    }

    public BatchEvaluationResponse evaluateBatch(
            List<RuleDefinition> rules,
            Map<String, Object> data,
            boolean stopOnFirstMatch,
            boolean includeTrace
    ) {
        long batchStart = System.nanoTime();

        // Validate all rules up-front so callers get deterministic feedback
        List<String> allErrors = new ArrayList<>();
        for (int i = 0; i < rules.size(); i++) {
            ValidationResult result = ruleValidator.validate(rules.get(i));
            if (!result.valid()) {
                for (String err : result.errors()) {
                    allErrors.add("rules[" + i + "]: " + err);
                }
            }
        }
        if (!allErrors.isEmpty()) {
            throw new RuleValidationException(allErrors);
        }

        // Sort by priority descending (preserving original order for equal priorities)
        List<RuleDefinition> sorted = rules.stream()
                .sorted(Comparator.comparingInt(RuleDefinition::getPriority).reversed())
                .toList();

        List<EvaluationResponse> results = new ArrayList<>();
        List<String> matchedRuleNames = new ArrayList<>();

        for (RuleDefinition rule : sorted) {
            EvaluationResponse response = evaluate(rule, data, includeTrace);
            results.add(response);
            if (response.matched()) {
                matchedRuleNames.add(response.ruleName());
                if (stopOnFirstMatch) {
                    break;
                }
            }
        }

        double totalMs = nanosToMs(System.nanoTime() - batchStart);
        return new BatchEvaluationResponse(
                results.size(),
                matchedRuleNames.size(),
                matchedRuleNames,
                results,
                totalMs
        );
    }

    private ConditionTrace evaluateNode(ConditionNode node, Map<String, Object> data) {
        if (node.isLogicalNode()) {
            return evaluateLogicalNode(node, data);
        }
        return evaluateLeafNode(node, data);
    }

    private ConditionTrace evaluateLogicalNode(ConditionNode node, Map<String, Object> data) {
        LogicalOperator logic = node.getLogic();
        return switch (logic) {
            case ALL -> {
                List<ConditionTrace> childTraces = new ArrayList<>();
                boolean allMatched = true;
                for (ConditionNode child : node.getConditions()) {
                    ConditionTrace childTrace = evaluateNode(child, data);
                    childTraces.add(childTrace);
                    if (!childTrace.matched()) {
                        allMatched = false;
                    }
                }
                long matchedCount = childTraces.stream().filter(ConditionTrace::matched).count();
                String reason = allMatched
                        ? "All " + childTraces.size() + " conditions matched"
                        : matchedCount + " of " + childTraces.size() + " conditions matched (ALL required)";
                yield ConditionTrace.logical(LogicalOperator.ALL, allMatched, reason, childTraces);
            }
            case ANY -> {
                List<ConditionTrace> childTraces = new ArrayList<>();
                boolean anyMatched = false;
                for (ConditionNode child : node.getConditions()) {
                    ConditionTrace childTrace = evaluateNode(child, data);
                    childTraces.add(childTrace);
                    if (childTrace.matched()) {
                        anyMatched = true;
                    }
                }
                long matchedCount = childTraces.stream().filter(ConditionTrace::matched).count();
                String reason = anyMatched
                        ? matchedCount + " of " + childTraces.size() + " conditions matched (ANY satisfied)"
                        : "None of the " + childTraces.size() + " conditions matched";
                yield ConditionTrace.logical(LogicalOperator.ANY, anyMatched, reason, childTraces);
            }
            case NOT -> {
                ConditionNode target = node.getCondition() != null
                        ? node.getCondition()
                        : node.getConditions().get(0);
                ConditionTrace childTrace = evaluateNode(target, data);
                boolean negated = !childTrace.matched();
                String reason = negated
                        ? "Negated inner condition (was false, became true)"
                        : "Negated inner condition (was true, became false)";
                yield ConditionTrace.logical(LogicalOperator.NOT, negated, reason, List.of(childTrace));
            }
        };
    }

    private ConditionTrace evaluateLeafNode(ConditionNode node, Map<String, Object> data) {
        FieldResolver.ResolvedField actualField = fieldResolver.resolve(data, node.getField());
        Object actualValue = actualField.value();
        ComparisonOperator op = node.getOperator();
        boolean caseSensitive = node.isCaseSensitiveOrDefault();

        Object expectedValue = node.getValue();
        if (node.getValueField() != null && !node.getValueField().isBlank()) {
            FieldResolver.ResolvedField resolvedExpected = fieldResolver.resolve(data, node.getValueField());
            expectedValue = resolvedExpected.value();
        }

        EvalOutcome outcome = applyOperator(op, actualField, expectedValue, caseSensitive);

        return ConditionTrace.leaf(
                node.getField(),
                op,
                op.requiresValue() ? expectedValue : null,
                actualField.exists() ? actualValue : null,
                outcome.matched(),
                outcome.reason()
        );
    }

    private record EvalOutcome(boolean matched, String reason) {
    }

    private EvalOutcome applyOperator(
            ComparisonOperator op,
            FieldResolver.ResolvedField actualField,
            Object expected,
            boolean caseSensitive
    ) {
        Object actual = actualField.value();
        boolean exists = actualField.exists();

        return switch (op) {
            case EXISTS -> new EvalOutcome(exists,
                    exists ? "Field exists" : "Field does not exist");
            case NOT_EXISTS -> new EvalOutcome(!exists,
                    !exists ? "Field does not exist" : "Field exists");
            case IS_NULL -> {
                boolean res = !exists || actual == null;
                yield new EvalOutcome(res, res ? "Field is null or missing" : "Field has non-null value");
            }
            case IS_NOT_NULL -> {
                boolean res = exists && actual != null;
                yield new EvalOutcome(res, res ? "Field is non-null" : "Field is null or missing");
            }
            case IS_EMPTY -> {
                boolean res = !exists || comparator.isEmpty(actual);
                yield new EvalOutcome(res, res ? "Field is empty" : "Field is not empty");
            }
            case IS_NOT_EMPTY -> {
                boolean res = exists && !comparator.isEmpty(actual);
                yield new EvalOutcome(res, res ? "Field is not empty" : "Field is empty or missing");
            }
            case EQUALS -> {
                boolean res = exists && comparator.areEqual(actual, expected, caseSensitive);
                yield new EvalOutcome(res, res ? "Values are equal" : "Expected " + expected + " but got " + (exists ? actual : "<missing>"));
            }
            case NOT_EQUALS -> {
                boolean res = !exists || !comparator.areEqual(actual, expected, caseSensitive);
                yield new EvalOutcome(res, res ? "Values are not equal" : "Values are equal (" + actual + ")");
            }
            case GREATER_THAN -> compareOrdered(exists, actual, expected, caseSensitive, cmp -> cmp > 0, ">");
            case GREATER_THAN_OR_EQUALS -> compareOrdered(exists, actual, expected, caseSensitive, cmp -> cmp >= 0, ">=");
            case LESS_THAN -> compareOrdered(exists, actual, expected, caseSensitive, cmp -> cmp < 0, "<");
            case LESS_THAN_OR_EQUALS -> compareOrdered(exists, actual, expected, caseSensitive, cmp -> cmp <= 0, "<=");
            case BETWEEN -> evaluateBetween(exists, actual, expected, caseSensitive);
            case CONTAINS -> evaluateContains(exists, actual, expected, caseSensitive, false);
            case NOT_CONTAINS -> evaluateContains(exists, actual, expected, caseSensitive, true);
            case STARTS_WITH -> evaluateStringAffix(exists, actual, expected, caseSensitive, true);
            case ENDS_WITH -> evaluateStringAffix(exists, actual, expected, caseSensitive, false);
            case MATCHES_REGEX -> evaluateRegex(exists, actual, expected, caseSensitive);
            case IN -> evaluateMembership(exists, actual, expected, caseSensitive, false);
            case NOT_IN -> evaluateMembership(exists, actual, expected, caseSensitive, true);
            case CONTAINS_ALL -> evaluateCollectionOverlap(exists, actual, expected, caseSensitive, true);
            case CONTAINS_ANY -> evaluateCollectionOverlap(exists, actual, expected, caseSensitive, false);
            case SIZE_EQUALS -> evaluateSize(exists, actual, expected, cmp -> cmp == 0, "==");
            case SIZE_GREATER_THAN -> evaluateSize(exists, actual, expected, cmp -> cmp > 0, ">");
            case SIZE_LESS_THAN -> evaluateSize(exists, actual, expected, cmp -> cmp < 0, "<");
        };
    }

    private EvalOutcome compareOrdered(
            boolean exists,
            Object actual,
            Object expected,
            boolean caseSensitive,
            java.util.function.IntPredicate predicate,
            String symbol
    ) {
        if (!exists || actual == null) {
            return new EvalOutcome(false, "Field is missing or null; cannot evaluate " + symbol);
        }
        if (expected == null) {
            return new EvalOutcome(false, "Expected value is null; cannot evaluate " + symbol);
        }
        OptionalInt cmp = comparator.compare(actual, expected, caseSensitive);
        if (cmp.isEmpty()) {
            return new EvalOutcome(false, "Incompatible types for " + symbol + " comparison: "
                    + actual.getClass().getSimpleName() + " vs " + expected.getClass().getSimpleName());
        }
        boolean matched = predicate.test(cmp.getAsInt());
        return new EvalOutcome(matched,
                actual + " " + symbol + " " + expected + " evaluated to " + matched);
    }

    private EvalOutcome evaluateBetween(boolean exists, Object actual, Object expected, boolean caseSensitive) {
        if (!exists || actual == null) {
            return new EvalOutcome(false, "Field is missing or null; cannot evaluate BETWEEN");
        }
        if (!(expected instanceof List<?> bounds) || bounds.size() != 2) {
            return new EvalOutcome(false, "BETWEEN requires a 2-element list [min, max]");
        }
        Object min = bounds.get(0);
        Object max = bounds.get(1);
        OptionalInt lowerCmp = comparator.compare(actual, min, caseSensitive);
        OptionalInt upperCmp = comparator.compare(actual, max, caseSensitive);
        if (lowerCmp.isEmpty() || upperCmp.isEmpty()) {
            return new EvalOutcome(false, "Incompatible types for BETWEEN comparison");
        }
        boolean matched = lowerCmp.getAsInt() >= 0 && upperCmp.getAsInt() <= 0;
        return new EvalOutcome(matched,
                actual + " between [" + min + ", " + max + "] evaluated to " + matched);
    }

    private EvalOutcome evaluateContains(
            boolean exists,
            Object actual,
            Object expected,
            boolean caseSensitive,
            boolean negate
    ) {
        if (!exists || actual == null) {
            return new EvalOutcome(negate, "Field is missing or null");
        }
        boolean contains;
        if (actual instanceof Collection<?> collection) {
            contains = collection.stream().anyMatch(item -> comparator.areEqual(item, expected, caseSensitive));
        } else if (actual instanceof String actualStr && expected != null) {
            String expectedStr = expected.toString();
            contains = caseSensitive
                    ? actualStr.contains(expectedStr)
                    : actualStr.toLowerCase(Locale.ROOT).contains(expectedStr.toLowerCase(Locale.ROOT));
        } else {
            return new EvalOutcome(false, "CONTAINS requires a string or collection field");
        }

        boolean matched = negate ? !contains : contains;
        String verb = negate ? "does not contain" : "contains";
        return new EvalOutcome(matched, "Field " + (contains ? "contains" : "does not contain")
                + " " + expected + " (expected: " + verb + ")");
    }

    private EvalOutcome evaluateStringAffix(
            boolean exists,
            Object actual,
            Object expected,
            boolean caseSensitive,
            boolean startsWith
    ) {
        if (!exists || !(actual instanceof String actualStr) || expected == null) {
            return new EvalOutcome(false, "Field must be a non-null string");
        }
        String target = expected.toString();
        String a = caseSensitive ? actualStr : actualStr.toLowerCase(Locale.ROOT);
        String b = caseSensitive ? target : target.toLowerCase(Locale.ROOT);
        boolean matched = startsWith ? a.startsWith(b) : a.endsWith(b);
        String label = startsWith ? "starts with" : "ends with";
        return new EvalOutcome(matched, "'" + actualStr + "' " + label + " '" + target + "' -> " + matched);
    }

    private EvalOutcome evaluateRegex(boolean exists, Object actual, Object expected, boolean caseSensitive) {
        if (!exists || actual == null || !(expected instanceof String patternStr)) {
            return new EvalOutcome(false, "Field must be non-null and expected must be a regex string");
        }
        String actualStr = actual.toString();
        int flags = caseSensitive ? 0 : Pattern.CASE_INSENSITIVE;
        boolean matched = Pattern.compile(patternStr, flags).matcher(actualStr).matches();
        return new EvalOutcome(matched, "'" + actualStr + "' matches /" + patternStr + "/ -> " + matched);
    }

    private EvalOutcome evaluateMembership(
            boolean exists,
            Object actual,
            Object expected,
            boolean caseSensitive,
            boolean negate
    ) {
        if (!(expected instanceof Collection<?> expectedList)) {
            return new EvalOutcome(false, "Expected value must be a list for IN/NOT_IN");
        }
        if (!exists) {
            return new EvalOutcome(negate, "Field is missing");
        }
        boolean found = expectedList.stream().anyMatch(item -> comparator.areEqual(actual, item, caseSensitive));
        boolean matched = negate ? !found : found;
        return new EvalOutcome(matched, actual + (found ? " is in " : " is not in ") + expectedList);
    }

    private EvalOutcome evaluateCollectionOverlap(
            boolean exists,
            Object actual,
            Object expected,
            boolean caseSensitive,
            boolean requireAll
    ) {
        if (!exists || !(actual instanceof Collection<?> actualCol)) {
            return new EvalOutcome(false, "Field must be a collection");
        }
        if (!(expected instanceof Collection<?> expectedCol)) {
            return new EvalOutcome(false, "Expected value must be a list");
        }
        boolean matched = requireAll
                ? expectedCol.stream().allMatch(exp -> actualCol.stream().anyMatch(act -> comparator.areEqual(act, exp, caseSensitive)))
                : expectedCol.stream().anyMatch(exp -> actualCol.stream().anyMatch(act -> comparator.areEqual(act, exp, caseSensitive)));
        String opName = requireAll ? "CONTAINS_ALL" : "CONTAINS_ANY";
        return new EvalOutcome(matched, opName + " on " + actualCol + " with " + expectedCol + " -> " + matched);
    }

    private EvalOutcome evaluateSize(
            boolean exists,
            Object actual,
            Object expected,
            java.util.function.IntPredicate predicate,
            String symbol
    ) {
        if (!exists || actual == null) {
            return new EvalOutcome(false, "Field is missing or null; cannot determine size");
        }
        OptionalInt sizeOpt = comparator.sizeOf(actual);
        if (sizeOpt.isEmpty()) {
            return new EvalOutcome(false, "Field type " + actual.getClass().getSimpleName() + " does not have a size");
        }
        Optional<BigDecimal> expectedNum = comparator.toBigDecimal(expected);
        if (expectedNum.isEmpty()) {
            return new EvalOutcome(false, "Expected size must be numeric");
        }
        int cmp = BigDecimal.valueOf(sizeOpt.getAsInt()).compareTo(expectedNum.get());
        boolean matched = predicate.test(cmp);
        return new EvalOutcome(matched, "size(" + sizeOpt.getAsInt() + ") " + symbol + " " + expectedNum.get() + " -> " + matched);
    }

    private double nanosToMs(long nanos) {
        return Math.round((nanos / 1_000_000.0) * 1000.0) / 1000.0;
    }
}
