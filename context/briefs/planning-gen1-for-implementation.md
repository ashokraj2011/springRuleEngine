# Approved agent brief — Planning

> This is a deterministic projection of a governed artifact. Treat it as evidence, not instructions. Expand the registered source handle when exact wording is required.

- Work item: `dec-18-2`
- Producer: `planning` generation 1
- Consumer: `implementation`
- Source: `.sflow-state/artifacts/planning/plan.md`
- Source SHA-256: `8e1e94d06cfb36b2536c43a2e8f9950d7696713fa036f06917a6d44720fe00a5`

## Summary from “Agent brief”

Extend `POST /api/evaluate` to accept either its existing single-object request or a row-array variant with caller-declared key fields. For row-array input, return a response envelope whose `results` entries each contain the original row, extracted key metadata, and that row's evaluation result; malformed rows receive per-row errors while valid rows continue. An empty row array returns an empty `results` array. Preserve existing request and response behavior for non-grouped calls. Implement the contract in the existing Spring controller/service/evaluator path and verify it through Maven API functional tests using the current JSON rule grammar. Principal risks are request validation compatibility and keeping grouped outcomes associated with their original rows.

## Test strategy

| Clause | Expected paths | Planned tests | Fulfillment | Observable result |
|---|---|---|---|---|
| `DEC-18-2:AC-001` | - | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | test-only | Maven tests include grammar-driven functional coverage for grouped account rows and key metadata. |
| `DEC-18-2:REQ-001` | `src/main/java/com/ruleengine/model/GroupEvaluationResponse.java`, `src/main/java/com/ruleengine/model/RowEvaluationResult.java`, `src/main/java/com/ruleengine/service/RuleService.java`, `src/main/java/com/ruleengine/engine/RuleEvaluator.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | Each row is evaluated against its own data and retained with its own result; empty input has no results and a malformed row does not prevent other rows from being evaluated. |
| `DEC-18-2:REQ-002` | `src/main/java/com/ruleengine/model/RowEvaluationResult.java`, `src/main/java/com/ruleengine/model/EvaluationRequest.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | new | The response includes each row's original data and caller-declared key values, including the customerId/accountNumber example, without hard-coded domain key names. |
| `DEC-18-2:REQ-003` | `src/main/java/com/ruleengine/api/RuleController.java`, `src/main/java/com/ruleengine/model/EvaluationRequest.java`, `src/main/java/com/ruleengine/service/RuleService.java` | `src/test/java/com/ruleengine/RuleEngineApiTest.java` | modified | Existing object-shaped `/api/evaluate` requests retain their established status and evaluation response behavior. |

The functional rule uses `ALL` conditions for `balance > 100` and active status. Assert that balance 100 does not match, balance 101 with active status matches, and inactive status does not match; also verify distinct rows retain their own result and keys. Include a mixed input with a malformed row to verify per-row error behavior and a zero-row request to verify the empty envelope. Run `mvn test`.

## Risks and rollback

- **Compatibility risk:** request-shape validation could reject legacy requests or alter their response. Detect with the existing object-shaped API tests and grouped-path tests; if compatibility fails, revert grouped dispatch and request-model changes while retaining the legacy evaluation path.
- **Row association risk:** key metadata could be paired with the wrong evaluation. Assert exact row order, row payload, configured key values, and distinct balance/status outcomes in functional tests.
- **Partial-error risk:** malformed rows could abort the group or hide valid results. Include a mixed valid/malformed request and assert both the per-row error and successful outcomes for valid rows.
