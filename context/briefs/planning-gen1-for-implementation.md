# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `eval-ccre`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `72882f73d9fe12e2180bf0054c33ae5b76d5fb5c66942024adc45f41561d89a6`

## Summary from “Agent brief”

Add a dedicated row-evaluation REST endpoint that accepts one existing `RuleDefinition` and an ordered list of JSON-object rows, then evaluates the rule independently against each row using the existing evaluator. Return one `EvaluationResponse` per input row in the same order, preserving the existing single and multi-rule endpoints. Verify the API with Maven/Spring MockMvc functional tests, especially same-row conjunction and one-result-per-row behavior. Main risks are changing existing endpoint behavior accidentally or associating results with the wrong input position.

## Test strategy

Run `mvn test` with Maven Surefire, including focused MockMvc functional coverage in the existing API test class. The tests will exercise the example `ALL` group over multiple named-object rows, assert per-row match values and positional result order, and include rows that separately satisfy different conditions to prove the conditions are not combined across rows. The test-only grammar clause uses the same approved rule representation; existing endpoints remain protected by the suite.

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `EVAL-CCRE:AC-001` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Maven functional test exercises the example conjunction and asserts a match and a non-match among row-aligned results. |
| `EVAL-CCRE:REQ-001` | `src/main/java/com/ruleengine/engine/RuleEvaluator.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Each result is evaluated against its own row; a pair of rows that separately satisfy different conditions both remain non-matching. |
| `EVAL-CCRE:REQ-002` | `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/model/RowEvaluationRequest.java`, `src/main/java/com/ruleengine/model/RowEvaluationResponse.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | The endpoint returns one result per JSON-object row in the same order as the request. |
| `EVAL-CCRE:REQ-003` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | The functional test uses the supported `ALL`/`AND`, `GT`, and `EQUALS` rule representation for the approved example. |

## Risks and rollback

The new route must not alter existing ad-hoc or multi-rule evaluation contracts; existing API tests and route-level assertions detect regressions. Independent row evaluation must not combine field values across rows; the cross-row non-match test detects that error. Ordered results must remain aligned to input rows; the API test asserts the output order. Rollback is limited to removing the dedicated route and its row request/response and service/evaluator additions; existing endpoints and models remain unchanged.
