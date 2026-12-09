# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `after-5`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `docs/stories/after-5/planning/plan.md`
- Source SHA-256: `2deebfd13c9aa0178b26ddcd33cb9026a49aadbc8cf19dc92d5b4b7663429202`

## Summary from “Agent brief”

Add a distinct `CONTAINS_REGEX` comparison operator for substring matching through the existing rule-evaluation API. Preserve `MATCHES_REGEX` and its `REGEX` alias as whole-string matches, per the recorded planning clarification. Extend operator validation and evaluation; prove matching, non-matching, invalid-pattern, and compatibility behavior with JUnit 5 API tests. Main risks are changing existing operator semantics accidentally and inconsistent validation.

## Test strategy

Use JUnit 5 API tests to POST sample rule definitions to `/api/evaluate`. Assert true for a pattern found within a longer string and false when no substring matches; assert malformed patterns produce the existing validation error response. Include regression cases proving `MATCHES_REGEX` and `REGEX` still require a whole-string match. Exercise the new token's appearance in `/api/operators` if needed to verify operator discovery. For the universal substring rule, use deterministic generated pattern/string cases and compare the engine result with the regex engine's `find()` result; do not add dependencies.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `AFTER-5:AC-001` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | A sample `CONTAINS_REGEX` rule is invoked and returns true for a match and false for a non-match. |
| `AFTER-5:REQ-001` | `src/main/java/com/ruleengine/model/ComparisonOperator.java` `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | `CONTAINS_REGEX` returns true for any matching substring and false when none matches; existing regex operators retain whole-string behavior. |
| `AFTER-5:REQ-002` | `src/main/java/com/ruleengine/engine/RuleValidator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | A malformed `CONTAINS_REGEX` pattern is rejected as a validation error, not returned as a boolean result. |

## Risks and rollback

The main compatibility risk is accidentally changing `MATCHES_REGEX`/`REGEX` from whole-string to substring matching; regression tests distinguish the two operators. Malformed patterns must be rejected during validation so evaluation cannot turn them into a false result; the invalid-pattern API test detects regressions. Rollback removes `CONTAINS_REGEX` dispatch and validation while leaving existing operators unchanged; no data migration or configuration change is planned.
