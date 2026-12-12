package com.ruleengine.engine;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class StatisticalEvaluator {

    public enum CentralTendencyType {
        MEAN,
        MODE,
        MEDIAN
    }

    // @clause:AFTER-FIX-2:REQ-001
    // Dispatches the requested statistic and returns its result as a BigDecimal list.
    public List<BigDecimal> evaluate(CentralTendencyType type, List<BigDecimal> values) {
        if (values.isEmpty()) {
            // @clause:AFTER-FIX-2:REQ-005
            // Rejects empty inputs consistently for every supported statistic.
            throw new IllegalArgumentException("Values must not be empty");
        }

        return switch (type) {
            case MEAN -> mean(values);
            case MODE -> mode(values);
            case MEDIAN -> median(values);
        };
    }

    // @clause:AFTER-FIX-2:REQ-002
    // Divides the sum by the count using DECIMAL128 to preserve fractional means.
    private List<BigDecimal> mean(List<BigDecimal> values) {
        BigDecimal sum = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return List.of(sum.divide(BigDecimal.valueOf(values.size()), MathContext.DECIMAL128));
    }

    // @clause:AFTER-FIX-2:REQ-003
    // Collects every value tied for the highest frequency using numeric equality.
    private List<BigDecimal> mode(List<BigDecimal> values) {
        Map<BigDecimal, Integer> frequencies = new TreeMap<>(BigDecimal::compareTo);
        for (BigDecimal value : values) {
            frequencies.merge(value, 1, Integer::sum);
        }

        int maxFrequency = frequencies.values().stream().mapToInt(Integer::intValue).max().orElseThrow();
        return frequencies.entrySet().stream()
                .filter(entry -> entry.getValue() == maxFrequency)
                .map(Map.Entry::getKey)
                .toList();
    }

    // @clause:AFTER-FIX-2:REQ-004
    // Sorts values and returns the middle item or DECIMAL128 average of the pair.
    private List<BigDecimal> median(List<BigDecimal> values) {
        List<BigDecimal> sorted = new ArrayList<>(values);
        sorted.sort(BigDecimal::compareTo);

        int middle = sorted.size() / 2;
        if (sorted.size() % 2 == 1) {
            return List.of(sorted.get(middle));
        }

        BigDecimal average = sorted.get(middle - 1)
                .add(sorted.get(middle))
                .divide(BigDecimal.valueOf(2), MathContext.DECIMAL128);
        return List.of(average);
    }
}
