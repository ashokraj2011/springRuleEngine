# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `gem-avg`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `a964ac1c22643292b22149fe37a04d5daf2812948e06078af89bb567b6ce9dbf`

## Summary from “Agent brief”

Add a library-level central-tendency calculator and a supported-type enum. Use `BigDecimal`, matching the repository's existing numeric convention. Add JUnit 5 unit tests for mean, median, mode, tie, and invalid-input behavior. The main risk is API placement and precision; both are addressed by a dedicated engine utility and decimal arithmetic.

## Test strategy

JUnit 5 will call `CentralTendencyCalculator.calculate` directly. Success tests cover MEAN, MEDIAN, MODE, and the smallest tied value. Rejection tests cover null or empty lists, null or unsupported types, null or non-numeric elements, NaN, and infinity. Maven Surefire output is the primary test witness.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `GEM-AVG:AC-001` | - | `src/test/java/com/ruleengine/CentralTendencyCalculatorTest.java` | test-only | Unit tests execute all supported behaviors and invalid-input handling. |
| `GEM-AVG:AC-002` | `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java` | `src/test/java/com/ruleengine/CentralTendencyCalculatorTest.java` | new | MEAN returns `5` for `[2, 4, 9]`. |
| `GEM-AVG:AC-003` | `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java` | `src/test/java/com/ruleengine/CentralTendencyCalculatorTest.java` | new | MEDIAN returns `5.5` for `[9, 2, 7, 4]`. |
| `GEM-AVG:AC-004` | `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java` | `src/test/java/com/ruleengine/CentralTendencyCalculatorTest.java` | new | MODE returns `1` for `[4, 1, 4, 2, 1]`. |
| `GEM-AVG:AC-005` | `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java` | `src/test/java/com/ruleengine/CentralTendencyCalculatorTest.java` | new | MODE returns the smallest value when frequencies tie. |
| `GEM-AVG:AC-006` | `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java` | `src/test/java/com/ruleengine/CentralTendencyCalculatorTest.java` | new | Invalid lists, types, and numeric elements throw `IllegalArgumentException`. |
| `GEM-AVG:REQ-001` | `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java`, `src/main/java/com/ruleengine/model/CentralTendencyType.java` | `src/test/java/com/ruleengine/CentralTendencyCalculatorTest.java` | new | One scalar is returned for each supported type. |
| `GEM-AVG:REQ-002` | `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java` | `src/test/java/com/ruleengine/CentralTendencyCalculatorTest.java` | new | MEAN equals sum divided by list size. |
| `GEM-AVG:REQ-003` | `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java` | `src/test/java/com/ruleengine/CentralTendencyCalculatorTest.java` | new | MEDIAN equals the middle or midpoint value. |
| `GEM-AVG:REQ-004` | `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java` | `src/test/java/com/ruleengine/CentralTendencyCalculatorTest.java` | new | MODE equals the highest-frequency value. |
| `GEM-AVG:REQ-005` | `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java` | `src/test/java/com/ruleengine/CentralTendencyCalculatorTest.java` | new | MODE returns the smallest tied value. |
| `GEM-AVG:REQ-006` | `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java` | `src/test/java/com/ruleengine/CentralTendencyCalculatorTest.java` | new | Null or empty lists throw `IllegalArgumentException`. |
| `GEM-AVG:REQ-007` | `src/main/java/com/ruleengine/engine/CentralTendencyCalculator.java`, `src/main/java/com/ruleengine/model/CentralTendencyType.java` | `src/test/java/com/ruleengine/CentralTendencyCalculatorTest.java` | new | Null types and invalid numeric elements throw `IllegalArgumentException`. |

## Risks and rollback

Precision loss, median ordering errors, and inconsistent mode ties are the main risks. Detect them with JUnit 5 examples and finite `BigDecimal` assertions. Use decimal arithmetic and an explicit smallest-tied-value comparison. Roll back only the added calculator, enum, and test files; no existing REST or persistence behavior is changed.
