package com.ruleengine.engine;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CentralTendencyCalculatorTest {

    private final CentralTendencyCalculator calculator = new CentralTendencyCalculator();

    // @ac:CLAUDE-1:AC-001
    @Test
    void calculatesEachSupportedTendency() {
        assertNumericEquals("2", calculator.calculate(CentralTendency.MEAN, decimals("1", "2", "3")));
        assertNumericEquals("2", calculator.calculate(CentralTendency.MODE, decimals("2", "1", "2", "3")));
        assertNumericEquals("2", calculator.calculate(CentralTendency.MEDIAN, decimals("3", "1", "2")));
    }

    // @ac:CLAUDE-1:AC-001
    @Test
    void supportsNegativeDecimalAndEvenMedianValues() {
        assertNumericEquals("1.5", calculator.calculate(
                CentralTendency.MEAN, decimals("-1.5", "2.5", "3.5")));
        assertNumericEquals("2.5", calculator.calculate(
                CentralTendency.MEDIAN, decimals("4", "1", "3", "2")));
        assertNumericEquals("-0.25", calculator.calculate(
                CentralTendency.MEDIAN, decimals("-1.5", "1")));
    }

    // @ac:CLAUDE-1:AC-001
    @Test
    void modeUsesFirstHighestFrequencyValue() {
        assertNumericEquals("2", calculator.calculate(
                CentralTendency.MODE, decimals("2", "3", "2", "3")));
        assertNumericEquals("4", calculator.calculate(
                CentralTendency.MODE, decimals("4", "1", "7")));
    }

    // @ac:CLAUDE-1:AC-001
    @Test
    void rejectsNullAndEmptyInputs() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(CentralTendency.MEAN, null));
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(CentralTendency.MEAN, List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(null, decimals("1")));
    }

    // @ac:CLAUDE-1:AC-001
    // @clause:CLAUDE-1:REQ-002
    @Test
    void propertyMeanAndMedianMatchReferenceCalculations() {
        Random random = new Random(31);
        for (int run = 0; run < 200; run++) {
            int size = 1 + random.nextInt(20);
            List<BigDecimal> values = new ArrayList<>();
            for (int index = 0; index < size; index++) {
                values.add(BigDecimal.valueOf(random.nextInt(2001) - 1000)
                        .add(BigDecimal.valueOf(random.nextInt(100), 2)));
            }

            BigDecimal sum = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            assertNumericEquals(sum.divide(BigDecimal.valueOf(size), java.math.MathContext.DECIMAL128).toString(),
                    calculator.calculate(CentralTendency.MEAN, values));

            List<BigDecimal> sorted = new ArrayList<>(values);
            sorted.sort(BigDecimal::compareTo);
            BigDecimal expectedMedian = sorted.size() % 2 == 1
                    ? sorted.get(sorted.size() / 2)
                    : sorted.get(sorted.size() / 2 - 1).add(sorted.get(sorted.size() / 2))
                    .divide(BigDecimal.valueOf(2), java.math.MathContext.DECIMAL128);
            assertNumericEquals(expectedMedian.toString(),
                    calculator.calculate(CentralTendency.MEDIAN, values));
        }
    }

    // @ac:CLAUDE-1:AC-001
    // @clause:CLAUDE-1:REQ-004
    @Test
    void propertyIsDeterministicAndDoesNotMutateInput() {
        Random random = new Random(47);
        for (int run = 0; run < 200; run++) {
            List<BigDecimal> values = new ArrayList<>();
            for (int index = 0; index < 1 + random.nextInt(20); index++) {
                values.add(BigDecimal.valueOf(random.nextInt(101) - 50));
            }
            List<BigDecimal> before = new ArrayList<>(values);
            for (CentralTendency tendency : CentralTendency.values()) {
                BigDecimal first = calculator.calculate(tendency, values);
                BigDecimal second = calculator.calculate(tendency, values);
                assertNumericEquals(first.toString(), second);
                assertEquals(before, values);
            }
        }
    }

    private static List<BigDecimal> decimals(String... values) {
        return List.of(values).stream().map(BigDecimal::new).toList();
    }

    private static void assertNumericEquals(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }
}
