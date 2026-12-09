# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `has_non_of`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `docs/stories/has_non_of/planning/plan.md`
- Source SHA-256: `4d3a3dc0d0e4cbc0851093b762b9b389260de9a49d62f2b62322b13b06645299`

## Summary from “Agent brief”

Add HAS_NON_OF as a comparison operator in the existing Spring rule-evaluation path. Extend the operator enum, validator collection-shape checks, and evaluator dispatch with a helper that compares every candidate against the expected list using `ValueComparator.areEqual`; prove the behavior with focused JUnit tests and the existing Maven test runner. The main risks are preserving current operator validation and avoiding accidental changes to case-sensitive, numeric, temporal, or collection equality.

## Test strategy

The existing Spring Boot test context exercises the public evaluation contract while the operator remains internal. Tests will submit JSON rules through `/api/evaluate`, assert the boolean `matched` result, and assert invalid list values return the repository's standard 400 validation response. `mvn test` is the authoritative runner.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `HAS_NON_OF:AC-001` | `src/main/java/com/ruleengine/model/ComparisonOperator.java` `src/main/java/com/ruleengine/engine/RuleEvaluator.java` `src/main/java/com/ruleengine/engine/RuleValidator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Unit tests cover matching/non-matching values, empty lists, duplicate/order independence, and invalid/null/non-list inputs; `mvn test` passes. |
| `HAS_NON_OF:REQ-001` | `src/main/java/com/ruleengine/model/ComparisonOperator.java` `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | A candidate list with no occurrence in the expected list matches, and one with any occurrence does not. |
| `HAS_NON_OF:REQ-002` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java` `src/main/java/com/ruleengine/engine/RuleValidator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Equality, empty-list, duplicate/order, and list-contract rejection behavior is observable through evaluation responses. |

## Risks and rollback

Potential regressions include treating the expected value as a scalar, bypassing `ValueComparator`, or changing validation of existing operators. Detect these with the focused cases plus the full `mvn test` suite. Roll back by reverting the enum, validator branch, evaluator branch/helper, and the added tests as one change; no data migration or external contract is introduced.
