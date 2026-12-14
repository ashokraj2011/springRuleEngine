package com.ruleengine.engine;

import com.ruleengine.model.ComparisonOperator;
import com.ruleengine.model.ConditionNode;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// @clause:ASHOK-101:REQ-003 Parses the approved qualified comparison grammar into the existing condition model.
@Component
public class SqlLikePredicateParser {

    public ParsedPredicate parse(String expression) {
        if (expression == null || expression.isBlank()) {
            throw invalid("Predicate must not be blank", 0);
        }

        Cursor cursor = new Cursor(expression);
        List<ConditionNode> conditions = new ArrayList<>();
        String namespace = null;
        do {
            ParsedComparison comparison = cursor.parseComparison();
            if (namespace == null) {
                namespace = comparison.namespace();
            } else if (!namespace.equals(comparison.namespace())) {
                throw invalid("A predicate may refer to only one namespace", cursor.position());
            }
            conditions.add(ConditionNode.leaf(
                    comparison.qualifiedField(),
                    comparison.operator(),
                    comparison.value()
            ));

            boolean separated = cursor.skipWhitespace();
            if (cursor.atEnd()) {
                break;
            }
            if (!separated || !cursor.consumeAnd()) {
                throw invalid("Expected AND between comparisons", cursor.position());
            }
        } while (true);

        ConditionNode condition = conditions.size() == 1
                ? conditions.get(0)
                : ConditionNode.all(conditions);
        return new ParsedPredicate(namespace, condition);
    }

    private static RuleValidationException invalid(String message, int position) {
        return new RuleValidationException(List.of(message + " at position " + position));
    }

    public record ParsedPredicate(String namespace, ConditionNode condition) {
    }

    private record ParsedComparison(
            String namespace,
            String qualifiedField,
            ComparisonOperator operator,
            Object value
    ) {
    }

    private static final class Cursor {

        private final String input;
        private int position;

        private Cursor(String input) {
            this.input = input;
        }

        private ParsedComparison parseComparison() {
            String namespace = parseIdentifier();
            if (!consume('.')) {
                throw invalid("Expected a namespace-qualified field", position);
            }

            StringBuilder field = new StringBuilder(namespace);
            int attributeCount = 0;
            do {
                field.append('.').append(parseIdentifier());
                attributeCount++;
            } while (consume('.'));

            skipWhitespace();
            ComparisonOperator operator;
            if (consume('>')) {
                if (peek('=')) {
                    throw invalid("Only the > comparison operator is supported", position);
                }
                operator = ComparisonOperator.GREATER_THAN;
            } else if (consume('=')) {
                if (peek('=')) {
                    throw invalid("Only the = comparison operator is supported", position);
                }
                operator = ComparisonOperator.EQUALS;
            } else {
                throw invalid("Expected > or = after the field", position);
            }

            skipWhitespace();
            Object value = parseLiteral();
            if (attributeCount == 0) {
                throw invalid("A field name is required after the namespace", position);
            }
            return new ParsedComparison(namespace, field.toString(), operator, value);
        }

        private String parseIdentifier() {
            skipWhitespace();
            int start = position;
            if (!isIdentifierStartAtCurrentPosition()) {
                throw invalid("Expected an identifier", position);
            }
            position++;
            while (position < input.length() && isIdentifierPart(input.charAt(position))) {
                position++;
            }
            return input.substring(start, position);
        }

        private Object parseLiteral() {
            if (position >= input.length()) {
                throw invalid("Expected a numeric or quoted-string literal", position);
            }
            if (input.charAt(position) == '\'') {
                return parseString();
            }
            return parseNumber();
        }

        private String parseString() {
            position++;
            StringBuilder value = new StringBuilder();
            while (position < input.length()) {
                char current = input.charAt(position++);
                if (current != '\'') {
                    value.append(current);
                } else if (position < input.length() && input.charAt(position) == '\'') {
                    value.append('\'');
                    position++;
                } else {
                    return value.toString();
                }
            }
            throw invalid("Unterminated string literal", position);
        }

        private BigDecimal parseNumber() {
            int start = position;
            if (peek('+') || peek('-')) {
                position++;
            }

            int integerStart = position;
            consumeDigits();
            if (position == integerStart) {
                throw invalid("Expected a numeric or quoted-string literal", position);
            }
            if (consumeCurrent('.')) {
                int fractionStart = position;
                consumeDigits();
                if (position == fractionStart) {
                    throw invalid("Expected digits after the decimal point", position);
                }
            }
            if (peek('e') || peek('E')) {
                position++;
                if (peek('+') || peek('-')) {
                    position++;
                }
                int exponentStart = position;
                consumeDigits();
                if (position == exponentStart) {
                    throw invalid("Expected digits in the numeric exponent", position);
                }
            }
            try {
                return new BigDecimal(input.substring(start, position));
            } catch (NumberFormatException exception) {
                throw invalid("Invalid numeric literal", start);
            }
        }

        private void consumeDigits() {
            while (position < input.length() && isDigit(input.charAt(position))) {
                position++;
            }
        }

        private boolean consumeAnd() {
            if (position + 3 > input.length()
                    || !input.regionMatches(true, position, "AND", 0, 3)) {
                return false;
            }
            int end = position + 3;
            if (end < input.length() && !Character.isWhitespace(input.charAt(end))) {
                return false;
            }
            position = end;
            return true;
        }

        private boolean consume(char expected) {
            skipWhitespace();
            return consumeCurrent(expected);
        }

        private boolean consumeCurrent(char expected) {
            if (!peek(expected)) {
                return false;
            }
            position++;
            return true;
        }

        private boolean peek(char expected) {
            return position < input.length() && input.charAt(position) == expected;
        }

        private boolean atEnd() {
            return position == input.length();
        }

        private boolean skipWhitespace() {
            int start = position;
            while (position < input.length() && Character.isWhitespace(input.charAt(position))) {
                position++;
            }
            return position > start;
        }

        private int position() {
            return position;
        }

        private static boolean isIdentifierStart(char value) {
            return value == '_' || value >= 'A' && value <= 'Z' || value >= 'a' && value <= 'z';
        }

        private boolean isIdentifierStartAtCurrentPosition() {
            return position < input.length() && isIdentifierStart(input.charAt(position));
        }

        private static boolean isIdentifierPart(char value) {
            return isIdentifierStart(value) || isDigit(value);
        }

        private static boolean isDigit(char value) {
            return value >= '0' && value <= '9';
        }
    }
}
