package com.ruleengine.engine;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Type-aware value comparator supporting numbers (BigDecimal), ISO-8601 dates/timestamps,
 * booleans, strings (case-sensitive or insensitive), and collections.
 */
@Component
public class ValueComparator {

    public boolean areEqual(Object actual, Object expected, boolean caseSensitive) {
        if (actual == null && expected == null) {
            return true;
        }
        if (actual == null || expected == null) {
            return false;
        }

        // Numeric comparison
        Optional<BigDecimal> actualNum = toBigDecimal(actual);
        Optional<BigDecimal> expectedNum = toBigDecimal(expected);
        if (actualNum.isPresent() && expectedNum.isPresent() && (actual instanceof Number || expected instanceof Number)) {
            return actualNum.get().compareTo(expectedNum.get()) == 0;
        }

        // Temporal comparison
        Optional<Instant> actualTime = toInstant(actual);
        Optional<Instant> expectedTime = toInstant(expected);
        if (actualTime.isPresent() && expectedTime.isPresent()) {
            return actualTime.get().equals(expectedTime.get());
        }

        // String comparison
        if (actual instanceof String a && expected instanceof String b) {
            return caseSensitive ? a.equals(b) : a.equalsIgnoreCase(b);
        }

        // Boolean comparison
        if (actual instanceof Boolean || expected instanceof Boolean) {
            return Boolean.parseBoolean(actual.toString()) == Boolean.parseBoolean(expected.toString())
                    && isBooleanLike(actual) && isBooleanLike(expected);
        }

        return Objects.equals(actual, expected);
    }

    public OptionalInt compare(Object actual, Object expected, boolean caseSensitive) {
        if (actual == null || expected == null) {
            return OptionalInt.empty();
        }

        // 1. Numeric comparison
        Optional<BigDecimal> actualNum = toBigDecimal(actual);
        Optional<BigDecimal> expectedNum = toBigDecimal(expected);
        if (actualNum.isPresent() && expectedNum.isPresent()) {
            return OptionalInt.of(actualNum.get().compareTo(expectedNum.get()));
        }

        // 2. ISO-8601 date/time comparison
        Optional<Instant> actualTime = toInstant(actual);
        Optional<Instant> expectedTime = toInstant(expected);
        if (actualTime.isPresent() && expectedTime.isPresent()) {
            return OptionalInt.of(actualTime.get().compareTo(expectedTime.get()));
        }

        // 3. String lexicographical comparison
        if (actual instanceof String a && expected instanceof String b) {
            return OptionalInt.of(caseSensitive ? a.compareTo(b) : a.compareToIgnoreCase(b));
        }

        return OptionalInt.empty();
    }

    public Optional<BigDecimal> toBigDecimal(Object value) {
        if (value == null) {
            return Optional.empty();
        }
        if (value instanceof BigDecimal bd) {
            return Optional.of(bd);
        }
        if (value instanceof Number n) {
            double d = n.doubleValue();
            if (Double.isNaN(d) || Double.isInfinite(d)) {
                return Optional.empty();
            }
            return Optional.of(new BigDecimal(n.toString()));
        }
        if (value instanceof String s && !s.isBlank()) {
            try {
                return Optional.of(new BigDecimal(s.trim()));
            } catch (NumberFormatException ignored) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    public Optional<Instant> toInstant(Object value) {
        if (value == null) {
            return Optional.empty();
        }
        if (value instanceof Instant instant) {
            return Optional.of(instant);
        }
        if (!(value instanceof String s) || s.isBlank()) {
            return Optional.empty();
        }
        String trimmed = s.trim();
        // Fast check to avoid parsing plain words or pure numbers as dates
        if (trimmed.length() < 10 || !Character.isDigit(trimmed.charAt(0))) {
            return Optional.empty();
        }
        try {
            return Optional.of(Instant.parse(trimmed));
        } catch (DateTimeParseException ignored) {
        }
        try {
            return Optional.of(OffsetDateTime.parse(trimmed).toInstant());
        } catch (DateTimeParseException ignored) {
        }
        try {
            return Optional.of(LocalDateTime.parse(trimmed).toInstant(ZoneOffset.UTC));
        } catch (DateTimeParseException ignored) {
        }
        try {
            return Optional.of(LocalDate.parse(trimmed).atStartOfDay(ZoneOffset.UTC).toInstant());
        } catch (DateTimeParseException ignored) {
        }
        return Optional.empty();
    }

    public OptionalInt sizeOf(Object value) {
        if (value == null) {
            return OptionalInt.empty();
        }
        if (value instanceof Collection<?> c) {
            return OptionalInt.of(c.size());
        }
        if (value instanceof Map<?, ?> m) {
            return OptionalInt.of(m.size());
        }
        if (value instanceof String s) {
            return OptionalInt.of(s.length());
        }
        return OptionalInt.empty();
    }

    public boolean isEmpty(Object value) {
        if (value == null) {
            return true;
        }
        if (value instanceof String s) {
            return s.isBlank();
        }
        if (value instanceof Collection<?> c) {
            return c.isEmpty();
        }
        if (value instanceof Map<?, ?> m) {
            return m.isEmpty();
        }
        return false;
    }

    private boolean isBooleanLike(Object val) {
        if (val instanceof Boolean) {
            return true;
        }
        if (val instanceof String s) {
            return "true".equalsIgnoreCase(s.trim()) || "false".equalsIgnoreCase(s.trim());
        }
        return false;
    }
}
