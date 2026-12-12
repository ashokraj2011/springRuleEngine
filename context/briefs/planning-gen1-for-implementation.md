# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `after-fix-2`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `c63c42083f48f9160d970df734ebc45f49a2543ddbfac83eac42061a6ea87641`

## Summary from “Agent brief”

Implement a standalone Java statistical evaluator under `com.ruleengine.engine`, using `BigDecimal` for numeric values and results. Its method accepts a central-tendency type and a list, returning a `List<BigDecimal>`: MEAN and MEDIAN produce one element, while MODE produces every tied value. Use DECIMAL128 for means, reject empty input with `IllegalArgumentException`, and do not wire the class into `RuleEvaluator` or add API behavior in this Story. Verify the approved clauses with JUnit 5 unit tests, first with a focused test run and then `mvn test`. No test execution is retained yet; the plan defines intended verification, not passing evidence.

## Test strategy

Every clause is verified by JUnit 5 tests in `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java`. The AC-001 row is test-only; the REQ rows trace the evaluator source and its test coverage. Run `mvn -Dtest=StatisticalEvaluatorTest test` for focused verification and `mvn test` for the full suite. No earlier execution is retained, so both results remain to be established during implementation.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `AFTER-FIX-2:AC-001` | - | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | test-only | JUnit tests cover each supported type, tied modes, even-sized median, and empty-list rejection. |
| `AFTER-FIX-2:REQ-001` | `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | new | The public method accepts MEAN, MODE, or MEDIAN plus numeric values and returns a list of BigDecimal results. |
| `AFTER-FIX-2:REQ-002` | `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | new | MEAN returns one BigDecimal using DECIMAL128 precision, preserving fractional results. |
| `AFTER-FIX-2:REQ-003` | `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | new | MODE returns all values with maximum frequency, including ties. |
| `AFTER-FIX-2:REQ-004` | `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | new | MEDIAN returns one middle value for odd counts and the average of the two middle values for even counts. |
| `AFTER-FIX-2:REQ-005` | `src/main/java/com/ruleengine/engine/StatisticalEvaluator.java` | `src/test/java/com/ruleengine/engine/StatisticalEvaluatorTest.java` | new | Each supported type rejects an empty list with IllegalArgumentException. |

## Risks and rollback

The principal correctness risks are incorrect DECIMAL128 division, treating BigDecimal values with different scales as different modes, and omitting tied modes or the empty-list error. Focused JUnit cases target these risks; the full Maven suite checks for regressions. The change is isolated to one evaluator class, so rollback is removal of that class and its test file. There are no planned API, persistence, or rule-engine integration changes to roll back.
