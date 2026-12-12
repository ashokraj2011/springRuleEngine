package com.ruleengine.engine;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatisticalEvaluatorTest {

    private static final int PROPERTY_RUNS = 200;
    private final StatisticalEvaluator evaluator = new StatisticalEvaluator();

    // @ac:AFTER-FIX-2:REQ-001
    @Test
    void acceptsEachTypeAndReturnsListResults() {
        assertBigDecimalList(List.of(bd("3")), evaluator.evaluate(
                StatisticalEvaluator.CentralTendencyType.MEAN, List.of(bd("2"), bd("4"))));
        assertBigDecimalList(List.of(bd("2")), evaluator.evaluate(
                StatisticalEvaluator.CentralTendencyType.MODE,
                List.of(bd("1"), bd("2"), bd("2"), bd("3"))));
        assertBigDecimalList(List.of(bd("2")), evaluator.evaluate(
                StatisticalEvaluator.CentralTendencyType.MEDIAN,
                List.of(bd("1"), bd("2"), bd("3"))));
    }

    // @ac:AFTER-FIX-2:AC-001
    @Test
    void coversApprovedAcceptanceExamplesAndEmptyInput() {
        assertBigDecimalList(List.of(bd("3")), evaluator.evaluate(
                StatisticalEvaluator.CentralTendencyType.MEAN, List.of(bd("2"), bd("4"))));
        assertBigDecimalList(List.of(bd("2")), evaluator.evaluate(
                StatisticalEvaluator.CentralTendencyType.MODE,
                List.of(bd("1"), bd("2"), bd("2"), bd("3"))));
        assertBigDecimalList(List.of(bd("1"), bd("2")), evaluator.evaluate(
                StatisticalEvaluator.CentralTendencyType.MODE,
                List.of(bd("1"), bd("1"), bd("2"), bd("2"))));
        assertBigDecimalList(List.of(bd("2")), evaluator.evaluate(
                StatisticalEvaluator.CentralTendencyType.MEDIAN,
                List.of(bd("1"), bd("2"), bd("3"))));
        assertBigDecimalList(List.of(bd("2.5")), evaluator.evaluate(
                StatisticalEvaluator.CentralTendencyType.MEDIAN,
                List.of(bd("1"), bd("2"), bd("3"), bd("4"))));

        for (StatisticalEvaluator.CentralTendencyType type
                : StatisticalEvaluator.CentralTendencyType.values()) {
            assertThrows(IllegalArgumentException.class, () -> evaluator.evaluate(type, List.of()));
        }
    }

    // @property:P2
    // @ac:AFTER-FIX-2:REQ-002
    @Test
    void meanMatchesDecimal128ReferenceForSeededInputs() {
        Random random = new Random(1337L);
        for (int run = 0; run < PROPERTY_RUNS; run++) {
            List<BigDecimal> values = randomValues(random, random.nextInt(20) + 1);
            BigDecimal sum = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal expected = sum.divide(BigDecimal.valueOf(values.size()), MathContext.DECIMAL128);

            List<BigDecimal> result = evaluator.evaluate(StatisticalEvaluator.CentralTendencyType.MEAN, values);
            assertEquals(1, result.size());
            assertEquals(0, expected.compareTo(result.get(0)), "run " + run + ", values " + values);
        }
    }

    // @property:P3
    // @ac:AFTER-FIX-2:REQ-003
    @Test
    void modeReturnsExactlyEveryMaximumFrequencyValueForSeededInputs() {
        Random random = new Random(1338L);
        for (int run = 0; run < PROPERTY_RUNS; run++) {
            List<BigDecimal> values = randomValues(random, random.nextInt(20) + 1);
            if (run % 2 == 0) {
                BigDecimal duplicate = values.get(random.nextInt(values.size()));
                values.add(duplicate.setScale(duplicate.scale() + 1));
            }

            Map<BigDecimal, Integer> frequencies = new TreeMap<>(BigDecimal::compareTo);
            for (BigDecimal value : values) {
                frequencies.merge(value, 1, Integer::sum);
            }
            int maxFrequency = frequencies.values().stream().mapToInt(Integer::intValue).max().orElseThrow();
            List<BigDecimal> expected = frequencies.entrySet().stream()
                    .filter(entry -> entry.getValue() == maxFrequency)
                    .map(Map.Entry::getKey)
                    .toList();

            List<BigDecimal> result = evaluator.evaluate(StatisticalEvaluator.CentralTendencyType.MODE, values);
            assertEquals(expected.size(), result.size(), "run " + run + ", values " + values);
            for (BigDecimal expectedMode : expected) {
                assertTrue(result.stream().anyMatch(actual -> actual.compareTo(expectedMode) == 0),
                        "missing mode " + expectedMode + " for run " + run);
            }
            for (BigDecimal actualMode : result) {
                assertEquals(maxFrequency, frequencies.get(actualMode),
                        "unexpected mode " + actualMode + " for run " + run);
            }
        }
    }

    // @property:P4
    // @ac:AFTER-FIX-2:REQ-004
    @Test
    void medianMatchesSortedReferenceForSeededInputs() {
        Random random = new Random(1339L);
        for (int run = 0; run < PROPERTY_RUNS; run++) {
            List<BigDecimal> values = randomValues(random, random.nextInt(20) + 1);
            List<BigDecimal> sorted = values.stream().sorted(BigDecimal::compareTo).toList();
            int middle = sorted.size() / 2;
            BigDecimal expected = sorted.size() % 2 == 1
                    ? sorted.get(middle)
                    : sorted.get(middle - 1).add(sorted.get(middle))
                            .divide(BigDecimal.valueOf(2), MathContext.DECIMAL128);

            List<BigDecimal> result = evaluator.evaluate(StatisticalEvaluator.CentralTendencyType.MEDIAN, values);
            assertEquals(1, result.size());
            assertEquals(0, expected.compareTo(result.get(0)), "run " + run + ", values " + values);
        }
    }

    // @property:P5
    // @ac:AFTER-FIX-2:REQ-005
    @Test
    void everySupportedTypeRejectsEmptyListsForSeededCalls() {
        Random random = new Random(1340L);
        StatisticalEvaluator.CentralTendencyType[] types =
                StatisticalEvaluator.CentralTendencyType.values();
        for (int run = 0; run < PROPERTY_RUNS; run++) {
            StatisticalEvaluator.CentralTendencyType type = types[random.nextInt(types.length)];
            assertThrows(IllegalArgumentException.class, () -> evaluator.evaluate(type, new ArrayList<>()));
        }
    }

    private static List<BigDecimal> randomValues(Random random, int size) {
        List<BigDecimal> values = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            int unscaled = random.nextInt(20_001) - 10_000;
            int scale = random.nextInt(5);
            values.add(BigDecimal.valueOf(unscaled, scale));
        }
        return values;
    }

    private static BigDecimal bd(String value) {
        return new BigDecimal(value);
    }

    private static void assertBigDecimalList(List<BigDecimal> expected, List<BigDecimal> actual) {
        assertEquals(expected.size(), actual.size());
        for (int i = 0; i < expected.size(); i++) {
            assertEquals(0, expected.get(i).compareTo(actual.get(i)));
        }
    }
}
