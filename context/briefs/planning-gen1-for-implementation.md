# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-16`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `9eb3bf12d322820c97e12b62ec8f7c4853e24f837e1e88abe9c7eca0e8fc18cf`

## Summary from “Agent brief”

Extend the existing `POST /api/evaluate` contract so `data` can carry an ordered account collection while preserving the current scalar response fields for legacy requests. Add an optional ordered row-results field to `EvaluationResponse`; reuse `RuleDefinition`, `ConditionNode`, `RuleValidator`, `FieldResolver`, and `ValueComparator` for each row rather than creating a second grammar. Update `RuleEvaluator`/`RuleService` to evaluate rows in input order and reject invalid row data, then add MockMvc functional coverage in `RuleEngineApiTest` and run `mvn test`. Main risks are response-record compatibility, numeric boundary handling, and accidental reordering.

## Test strategy

Each authoritative clause is proved by the exact functional test file listed in the table below. `Expected paths` contains product source only and `Planned tests` contains test files only; all paths are repository-relative and backticked. The inherited verification method is `test` for every approved clause.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `DEC-16:AC-001` | `src/main/java/com/ruleengine/model/EvaluationRequest.java`, `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Maven functional tests exercise the supported grammar and ordered row-wise results. |
| `DEC-16:REQ-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Each row applies balance greater than 100 AND status active through the existing rule grammar. |
| `DEC-16:REQ-002` | `src/main/java/com/ruleengine/model/EvaluationResponse.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Response contains one ordered row result per input tuple, including non-matches. |
| `DEC-16:REQ-003` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Malformed rules and missing, null, or non-numeric row values are rejected and never become matches. |
| `DEC-16:REQ-004` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | A valid empty account collection returns no row results. |

## Risks and rollback

The response record is a Java record, so adding a component can break constructor call sites; compile and full Maven tests detect this, and update all affected constructors in one change. Numeric comparison can mishandle the exact threshold or non-numeric values; API tests cover 100, 101 active, inactive, null, and non-numeric cases. A collection loop could reorder rows or accidentally alter scalar behavior; tests assert input order and retain the existing scalar tests. Rollback is a source-only revert of the model/evaluator/test changes, leaving stored rules, batch evaluation, and existing scalar endpoint behavior untouched.
