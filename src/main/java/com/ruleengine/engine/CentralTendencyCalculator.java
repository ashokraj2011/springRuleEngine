package com.ruleengine.engine;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;

public class CentralTendencyCalculator {

    private static final MathContext CALCULATION_CONTEXT = MathContext.DECIMAL128;

    // @clause:CLAUDE-1:REQ-001
    // Exposes one public calculation boundary for each supported tendency and returns a BigDecimal.
    // @clause:CLAUDE-1:REQ-002
    // Uses BigDecimal arithmetic and a defensive sorted copy for precise mean and median results.
    // @clause:CLAUDE-1:REQ-003
    // Counts numerically equal values and retains the first value with the highest frequency.
    // @clause:CLAUDE-1:REQ-004
    // Reads caller values without reordering them and produces the same result for repeated calls.
    public BigDecimal calculate(CentralTendency tendency, List<BigDecimal> values) {
        if (tendency == null) {
            throw new IllegalArgumentException("Central tendency type must not be null");
        }
        if (values == null || values.isEmpty()) {
            throw new IllegalArgumentException("Values must not be null or empty");
        }

        return switch (tendency) {
            case MEAN -> mean(values);
            case MODE -> mode(values);
            case MEDIAN -> median(values);
        };
    }

    private BigDecimal mean(List<BigDecimal> values) {
        BigDecimal sum = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(values.size()), CALCULATION_CONTEXT);
    }

    private BigDecimal mode(List<BigDecimal> values) {
        BigDecimal selected = values.get(0);
        int highestFrequency = 0;
        for (int i = 0; i < values.size(); i++) {
            int frequency = 0;
            for (BigDecimal value : values) {
                if (value.compareTo(values.get(i)) == 0) {
                    frequency++;
                }
            }
            if (frequency > highestFrequency) {
                highestFrequency = frequency;
                selected = values.get(i);
            }
        }
        return selected;
    }

    private BigDecimal median(List<BigDecimal> values) {
        List<BigDecimal> sorted = new ArrayList<>(values);
        sorted.sort(BigDecimal::compareTo);
        int middle = sorted.size() / 2;
        if (sorted.size() % 2 == 1) {
            return sorted.get(middle);
        }
        return sorted.get(middle - 1)
                .add(sorted.get(middle))
                .divide(BigDecimal.valueOf(2), CALCULATION_CONTEXT);
    }
}
