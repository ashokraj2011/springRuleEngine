# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `after-fix1`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `6085e78523a1e6bd66f10d104fd2f0e3e7b57c2db9a779de1d50ace8f90149db`

## Summary from “Agent brief”

Add a standalone Java library helper, `com.ruleengine.engine.StatisticalEvaluator`, with a `CentralTendency` enum and an `evaluate` method accepting a type and numeric list. Return `BigDecimal`; use DECIMAL128 for non-terminating means. Keep the helper out of Spring rule JSON/operator wiring: the caller obtains the statistic and supplies it to existing rule evaluation. Add focused JUnit 5 tests in `StatisticalEvaluatorTest`; run `mvn test`. Preserve existing rule and HTTP contracts. No test execution is retained from the specification phase.

## Test strategy

Each approved clause is verified by focused JUnit 5 tests in `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java`; the full Maven Surefire suite is also run to detect regressions.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `AFTER-FIX1:AC-001` | - | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | test-only | Unit tests exercise MEAN, MODE, MEDIAN, fractional results, MODE ties, empty input, and nonnumeric input. |
| `AFTER-FIX1:REQ-001` | `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | new | A caller selects a central-tendency enum and supplies a numeric list to the standalone helper. |
| `AFTER-FIX1:REQ-002` | `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | new | MEAN returns the arithmetic mean as `BigDecimal`, retaining fractional values; non-terminating division uses DECIMAL128. |
| `AFTER-FIX1:REQ-003` | `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | new | MEDIAN returns the center value, or the DECIMAL128 mean of the two center values for an even-sized list. |
| `AFTER-FIX1:REQ-004` | `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | new | MODE returns a most-frequent value; any value tied for highest frequency is valid. |
| `AFTER-FIX1:REQ-005` | `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | new | Empty lists and lists containing nonnumeric members throw a documented `IllegalArgumentException` and return no result. |

## Risks and rollback

Risks: MODE tie iteration order is intentionally unspecified, so tests must assert membership in the set of tied modes rather than one arbitrary winner. DECIMAL128 is the agreed representation for non-terminating fractional results. Conversion or validation mistakes are detected by the focused unit suite and full Maven suite. Rollback is additive: remove the helper and its test file; no persisted data, rule schema, controller, or configuration needs migration. Existing `RuleEvaluator`, `ComparisonOperator`, and REST contracts remain unchanged.
